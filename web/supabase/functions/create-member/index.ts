import { createClient } from 'https://esm.sh/@supabase/supabase-js@2'

const corsHeaders = {
  'Access-Control-Allow-Origin': Deno.env.get('ALLOWED_ORIGIN') ?? '',
  'Access-Control-Allow-Headers': 'authorization, x-client-info, apikey, content-type',
}

Deno.serve(async (req) => {
  if (req.method === 'OPTIONS') return new Response('ok', { headers: corsHeaders })

  try {
    const authHeader = req.headers.get('Authorization')
    if (!authHeader) {
      return new Response(JSON.stringify({ error: 'Unauthorized' }), { status: 401, headers: corsHeaders })
    }

    const supabaseUrl = Deno.env.get('SUPABASE_URL')!
    const serviceKey = Deno.env.get('SUPABASE_SERVICE_ROLE_KEY')!
    const anonKey = Deno.env.get('SUPABASE_ANON_KEY')!

    const callerClient = createClient(supabaseUrl, anonKey, {
      global: { headers: { Authorization: authHeader } },
    })
    const { data: { user } } = await callerClient.auth.getUser()
    if (!user) {
      return new Response(JSON.stringify({ error: 'Invalid session' }), { status: 401, headers: corsHeaders })
    }

    const adminClient = createClient(supabaseUrl, serviceKey)
    const { data: callerProfile } = await adminClient
      .from('profiles')
      .select('role, is_active')
      .eq('id', user.id)
      .single()

    if (!callerProfile?.is_active || callerProfile.role !== 'ADMIN') {
      return new Response(JSON.stringify({ error: 'Forbidden' }), { status: 403, headers: corsHeaders })
    }

    const { loginId, fullName, password, role, designation } = await req.json()
    const cleanId = String(loginId ?? '').trim().toLowerCase()
    const cleanName = String(fullName ?? '').trim()
    if (cleanId.length < 3 || cleanName.length < 2 || String(password ?? '').length < 6) {
      return new Response(JSON.stringify({ error: 'Invalid input' }), { status: 400, headers: corsHeaders })
    }

    const { data: existing } = await adminClient
      .from('profiles')
      .select('id')
      .eq('login_id', cleanId)
      .maybeSingle()

    if (existing) {
      return new Response(JSON.stringify({ error: 'Duplicate login ID' }), { status: 409, headers: corsHeaders })
    }

    const { data: created, error: createErr } = await adminClient.auth.admin.createUser({
      email: `${cleanId}@samclub.rdgms.local`,
      password: String(password),
      email_confirm: true,
    })
    if (createErr || !created.user) throw createErr

    await adminClient.from('profiles').insert({
      id: created.user.id,
      login_id: cleanId,
      full_name: cleanName,
      role: role === 'ADMIN' ? 'ADMIN' : 'STUDENT',
      designation: String(designation ?? 'Student Researcher').trim(),
      is_active: true,
    })

    return new Response(JSON.stringify({ ok: true, id: created.user.id }), {
      status: 201,
      headers: corsHeaders,
    })
  } catch (err) {
    return new Response(JSON.stringify({ error: String(err) }), {
      status: 500,
      headers: corsHeaders,
    })
  }
})
