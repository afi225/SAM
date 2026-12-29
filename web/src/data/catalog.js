// Scientific Catalog & Seeded Content for SAM CLUB Portal

export const QUOTES = [
  {
    textEn: 'Somewhere, something incredible is waiting to be known.',
    textTa: 'எங்கோ ஓரிடத்தில், நம்பமுடியாத ஒன்று அறியப்படக் காத்திருக்கிறது.',
    author: 'Carl Sagan',
  },
  {
    textEn: 'An equation means nothing to me unless it expresses a thought of God.',
    textTa: 'ஒரு சமன்பாடு இறைவனின் சிந்தனையை வெளிப்படுத்தாதவரை எனக்குப் பொருளற்றது.',
    author: 'Srinivasa Ramanujan',
  },
  {
    textEn: 'The essence of science is independent thinking, hard work, and not equipment.',
    textTa: 'அறிவியலின் சாரம் சுயாதீன சிந்தனையும் கடின உழைப்புமே, கருவிகள் அல்ல.',
    author: 'Sir C. V. Raman',
  },
  {
    textEn: 'Dream, dream, dream. Dreams transform into thoughts and thoughts result in action.',
    textTa: 'கனவு காணுங்கள்; கனவுகள் எண்ணங்களாக மாறிச் செயலாக வெளிப்படும்.',
    author: 'Dr. A. P. J. Abdul Kalam',
  },
];

export const DISCIPLINES = [
  { id: 'sci', nameEn: 'Science', nameTa: 'அறிவியல்', tagEn: 'Inquiry', tagTa: 'ஆராய்ச்சி', color: '#00F0FF', symbol: '⚗' },
  { id: 'ast', nameEn: 'Astronomy', nameTa: 'வானியல்', tagEn: 'Cosmos', tagTa: 'அண்டம்', color: '#38BDF8', symbol: '✦' },
  { id: 'mat', nameEn: 'Mathematics', nameTa: 'கணிதம்', tagEn: 'Proofs', tagTa: 'நிரூபணம்', color: '#6366F1', symbol: 'π' },
  { id: 'phy', nameEn: 'Physics', nameTa: 'இயற்பியல்', tagEn: 'Forces', tagTa: 'விசைகள்', color: '#3B82F6', symbol: 'Ω' },
  { id: 'che', nameEn: 'Chemistry', nameTa: 'வேதியியல்', tagEn: 'Matter', tagTa: 'பருப்பொருள்', color: '#10B981', symbol: '⬡' },
  { id: 'bio', nameEn: 'Biology', nameTa: 'உயிரியல்', tagEn: 'Life', tagTa: 'உயிர்', color: '#F59E0B', symbol: '✿' },
  { id: 'tec', nameEn: 'Technology', nameTa: 'தொழில்நுட்பம்', tagEn: 'Systems', tagTa: 'அமைப்புகள்', color: '#A855F7', symbol: '◈' },
  { id: 'res', nameEn: 'Research', nameTa: 'ஆய்வு', tagEn: 'Evidence', tagTa: 'ஆதாரம்', color: '#F43F5E', symbol: '∫' },
];

export const DISCOVERIES = [
  {
    titleEn: 'Chandrayaan-3 South Pole Measurements',
    titleTa: 'சந்திரயான்-3 தென் துருவ அளவீடுகள்',
    summaryEn:
      "ISRO's Vikram lander and Pragyan rover confirmed sulfur and recorded sharp lunar topsoil temperature gradients near 69.37° S.",
    summaryTa:
      'இஸ்ரோவின் விக்ரம் லேண்டர் மற்றும் பிரக்யான் ரோவர் 69.37° S பகுதியில் சல்பர் இருப்பதையும் வெப்பநிலை வேறுபாட்டையும் உறுதிப்படுத்தின.',
    year: '2023',
    source: 'ISRO / Nature Geoscience',
    field: 'Space Science',
  },
  {
    titleEn: 'JWST Early Galaxy Spectroscopy',
    titleTa: 'ஜேம்ஸ் வெப் தொடக்கக்கால விண்மீன் திரள்கள்',
    summaryEn:
      'Webb revealed luminous, compact galaxies formed within ~300 million years after the Big Bang, refining early structure formation models.',
    summaryTa:
      'பெருவெடிப்பிற்கு சுமார் 30 கோடி ஆண்டுகளுக்குள்ளேயே உருவான ஒளிமிகுந்த விண்மீன் திரள்களை JWST கண்டறிந்தது.',
    year: '2024',
    source: 'NASA / ESA / CSA — STScI',
    field: 'Astronomy',
  },
  {
    titleEn: 'Euclid First Deep-Field Cosmic Map',
    titleTa: 'யூக்ளிட் விண்வெளி வரைபடம்',
    summaryEn:
      "ESA's Euclid mission released sweeping mosaic maps to probe dark matter distribution and cosmic acceleration across billions of light-years.",
    summaryTa:
      'கரும்பொருள் மற்றும் பிரபஞ்ச விரிவாக்கத்தை அளவிட யூக்ளிட் தொலைநோக்கி முதல் விரிவான விண்வெளி வரைபடத்தை வெளியிட்டது.',
    year: '2024',
    source: 'European Space Agency (ESA)',
    field: 'Astrophysics',
  },
];

export const CONSTELLATIONS = [
  {
    id: 'orion',
    nameEn: 'Orion (The Hunter)',
    nameTa: 'ஓரியன் (மிருகசீரிஷம் / வேடன்)',
    category: 'Equatorial',
    seasonEn: 'Dec – Mar evenings from Muthupettai (10.40° N)',
    seasonTa: 'டிசம்பர் – மார்ச் மாலை வேளைகளில் முத்துப்பேட்டையில் தெளிவாகத் தெரியும்',
    loreEn:
      'Prominently visible across Tamil Nadu winter skies. Its three-star belt points southeast toward Sirius, the brightest night-sky star.',
    loreTa:
      'தமிழ்நாட்டின் குளிர்கால இரவு வானில் மிகத் தெளிவாகத் தெரியும். இதன் இடுப்புப் பகுதி மூன்று நட்சத்திரங்கள் சிரியஸ் விண்மீனைக் காட்டுகின்றன.',
    stars: [
      { id: 'betelgeuse', name: 'Betelgeuse', tamilName: 'திருவாதிரை', x: 0.3, y: 0.2, magnitude: 0.5, distanceLy: '~550 ly', spectralClass: 'M1–2 Ia-ab', noteEn: 'Red supergiant nearing the end of core fuel fusion.', noteTa: 'சிவப்பு மீப்பெரு விண்மீன்; அதிக ஒளிர்வு கொண்டது.' },
      { id: 'bellatrix', name: 'Bellatrix', tamilName: 'பெல்லாட்ரிக்ஸ்', x: 0.68, y: 0.24, magnitude: 1.6, distanceLy: '~250 ly', spectralClass: 'B2 III', noteEn: "Hot blue-white giant forming Orion's western shoulder.", noteTa: 'வெப்பமான நீல-வெள்ளை பெரு விண்மீன்.' },
      { id: 'alnitak', name: 'Alnitak', tamilName: 'அல்னிடாக்', x: 0.4, y: 0.5, magnitude: 1.7, distanceLy: '~1,260 ly', spectralClass: 'O9.5 Ib', noteEn: "Eastern star of Orion's Belt near the Horsehead Nebula.", noteTa: 'ஓரியன் இடுப்புப் பகுதியின் கிழக்கு நட்சத்திரம்.' },
      { id: 'alnilam', name: 'Alnilam', tamilName: 'அல்நிலாம்', x: 0.5, y: 0.51, magnitude: 1.7, distanceLy: '~2,000 ly', spectralClass: 'B0 Ia', noteEn: "Massive blue supergiant at the center of Orion's Belt.", noteTa: 'இடுப்புப் பகுதியின் மைய நீல மீப்பெரு விண்மீன்.' },
      { id: 'mintaka', name: 'Mintaka', tamilName: 'மிண்டாகா', x: 0.6, y: 0.52, magnitude: 2.2, distanceLy: '~1,200 ly', spectralClass: 'O9.5 II', noteEn: 'Lies almost directly on the celestial equator.', noteTa: 'வானியல் பூமத்திய ரேகைக்கு மிக அருகில் அமைந்துள்ளது.' },
      { id: 'saiph', name: 'Saiph', tamilName: 'சைஃப்', x: 0.34, y: 0.8, magnitude: 2.1, distanceLy: '~650 ly', spectralClass: 'B0.5 Ia', noteEn: 'Blue supergiant marking the eastern knee.', noteTa: 'கிழக்கு முழங்காலைக் குறிக்கும் நீல மீப்பெரு விண்மீன்.' },
      { id: 'rigel', name: 'Rigel', tamilName: 'ரைஜெல்', x: 0.67, y: 0.77, magnitude: 0.1, distanceLy: '~860 ly', spectralClass: 'B8 Ia', noteEn: 'Brightest star in Orion; blue supergiant ~120,000× Solar luminosity.', noteTa: 'ஓரியனின் மிகப் பிரகாசமான நீல மீப்பெரு விண்மீன்.' },
    ],
    edges: [
      ['betelgeuse', 'bellatrix'],
      ['betelgeuse', 'alnitak'],
      ['bellatrix', 'mintaka'],
      ['alnitak', 'alnilam'],
      ['alnilam', 'mintaka'],
      ['alnitak', 'saiph'],
      ['mintaka', 'rigel'],
      ['saiph', 'rigel'],
    ],
  },
  {
    id: 'ursa_major',
    nameEn: 'Ursa Major / Saptarishi',
    nameTa: 'சப்தரிஷி மண்டலம் (பெரும் கரடி)',
    category: 'Northern',
    seasonEn: 'Mar – Jul evenings (low near northern horizon at 10.40° N)',
    seasonTa: 'மார்ச் – ஜூலை மாலை வேளைகளில் வடக்கு அடிவானத்திற்கு மேல் தெரியும்',
    loreEn:
      'Known in Indian astronomy as Saptarishi Mandala (Seven Sages). Merak and Dubhe act as pointer stars toward Polaris (Dhruva).',
    loreTa:
      'இந்திய வானியலில் சப்தரிஷி மண்டலம் என அழைக்கப்படுகிறது. மேராக் மற்றும் துபே நட்சத்திரங்கள் துருவ நட்சத்திரத்தைக் காட்டுகின்றன.',
    stars: [
      { id: 'dubhe', name: 'Dubhe', tamilName: 'கிரது', x: 0.24, y: 0.3, magnitude: 1.8, distanceLy: '~123 ly', spectralClass: 'K0 III', noteEn: 'Northern pointer star toward Polaris.', noteTa: 'துருவ நட்சத்திரத்தைக் காட்டும் வடக்கு முனை விண்மீன்.' },
      { id: 'merak', name: 'Merak', tamilName: 'புலஹர்', x: 0.27, y: 0.5, magnitude: 2.4, distanceLy: '~79 ly', spectralClass: 'A1 V', noteEn: 'Southern pointer star paired with Dubhe.', noteTa: 'துபேயுடன் இணைந்து துருவத்தைக் காட்டும் விண்மீன்.' },
      { id: 'phecda', name: 'Phecda', tamilName: 'புலஸ்தியர்', x: 0.44, y: 0.55, magnitude: 2.4, distanceLy: '~83 ly', spectralClass: 'A0 Ve', noteEn: 'Lower inner bowl star.', noteTa: 'கிண்ணப் பகுதியின் கீழ் உள் நட்சத்திரம்.' },
      { id: 'megrez', name: 'Megrez', tamilName: 'அத்ரி', x: 0.46, y: 0.36, magnitude: 3.3, distanceLy: '~81 ly', spectralClass: 'A3 V', noteEn: 'Faintest of the seven Saptarishi stars.', noteTa: 'ஏழு விண்மீன்களில் ஒளி குறைந்தது.' },
      { id: 'alioth', name: 'Alioth', tamilName: 'ஆங்கிரஸ்', x: 0.6, y: 0.34, magnitude: 1.8, distanceLy: '~83 ly', spectralClass: 'A1 III-IV', noteEn: 'Brightest star in Ursa Major.', noteTa: 'சப்தரிஷி குழுவின் மிகப் பிரகாசமான விண்மீன்.' },
      { id: 'mizar', name: 'Mizar', tamilName: 'வசிஷ்டர் (அருந்ததி)', x: 0.72, y: 0.37, magnitude: 2.2, distanceLy: '~83 ly', spectralClass: 'A2 V', noteEn: 'Famous naked-eye visual double with Alcor (Arundhati).', noteTa: 'அல்கோர் (அருந்ததி) உடன் கூடிய பிரபல இரட்டை விண்மீன்.' },
      { id: 'alkaid', name: 'Alkaid', tamilName: 'மரீசி', x: 0.85, y: 0.5, magnitude: 1.9, distanceLy: '~104 ly', spectralClass: 'B3 V', noteEn: 'Hot blue star marking the handle tip.', noteTa: 'கைப்பிடி முனையில் உள்ள வெப்பமான நீல விண்மீன்.' },
    ],
    edges: [
      ['dubhe', 'merak'],
      ['merak', 'phecda'],
      ['phecda', 'megrez'],
      ['megrez', 'dubhe'],
      ['megrez', 'alioth'],
      ['alioth', 'mizar'],
      ['mizar', 'alkaid'],
    ],
  },
  {
    id: 'scorpius',
    nameEn: 'Scorpius (The Scorpion)',
    nameTa: 'விருச்சிகம் (தேள் விண்மீன் குழு)',
    category: 'Southern',
    seasonEn: 'May – Aug evenings (high overhead from Muthupettai)',
    seasonTa: 'மே – ஆகஸ்ட் மாலை வேளைகளில் முத்துப்பேட்டையில் தலைக்கு மேல் உயரமாகத் தெரியும்',
    loreEn:
      'Its curving tail stands majestically above coastal Tamil Nadu in summer, anchored by the fiery red supergiant Antares (Kettai).',
    loreTa:
      'கோடை இரவுகளில் கடலோரத் தமிழ்நாட்டில் வளைந்த வால் வடிவுடன் அழகாகத் தெரியும். இதன் இதயம் கேட்டை (Antares) சிவப்பு மீப்பெரு விண்மீன்.',
    stars: [
      { id: 'acrab', name: 'Acrab', tamilName: 'அக்ராப்', x: 0.25, y: 0.22, magnitude: 2.6, distanceLy: '~400 ly', spectralClass: 'B1 V', noteEn: 'Northern claw star system.', noteTa: 'வடக்குக் கொடுக்கு விண்மீன்.' },
      { id: 'dschubba', name: 'Dschubba', tamilName: 'அனுஷம்', x: 0.22, y: 0.34, magnitude: 2.3, distanceLy: '~440 ly', spectralClass: 'B0.3 IV', noteEn: "Bright blue subgiant at Scorpius' crown.", noteTa: 'விருச்சிகத் தலையில் உள்ள நீல விண்மீன்.' },
      { id: 'antares', name: 'Antares', tamilName: 'கேட்டை', x: 0.4, y: 0.42, magnitude: 1.0, distanceLy: '~550 ly', spectralClass: 'M1.5 Iab', noteEn: "Red supergiant meaning 'rival of Mars'.", noteTa: 'செவ்வாய்க்கு நிகரான சிவப்பு நிறம் கொண்ட மீப்பெரு விண்மீன்.' },
      { id: 'epsilon_sco', name: 'Larawag', tamilName: 'லாராவாக்', x: 0.56, y: 0.6, magnitude: 2.3, distanceLy: '~64 ly', spectralClass: 'K1 III', noteEn: 'Orange giant marking the curving body.', noteTa: 'வளைந்த உடற்பகுதியில் உள்ள ஆரஞ்சு விண்மீன்.' },
      { id: 'sargas', name: 'Sargas', tamilName: 'சர்காஸ்', x: 0.64, y: 0.78, magnitude: 1.9, distanceLy: '~300 ly', spectralClass: 'F0 II', noteEn: 'Luminous yellow-white bright giant.', noteTa: 'ஒளிமிகுந்த மஞ்சள்-வெள்ளை பெரு விண்மீன்.' },
      { id: 'shaula', name: 'Shaula', tamilName: 'மூலம் (ஷௌலா)', x: 0.79, y: 0.74, magnitude: 1.6, distanceLy: '~570 ly', spectralClass: 'B1.5 IV', noteEn: 'Stinger star at the tip of the scorpion tail.', noteTa: 'தேளின் வால் நுனியில் உள்ள பிரகாசமான விண்மீன்.' },
    ],
    edges: [
      ['acrab', 'dschubba'],
      ['dschubba', 'antares'],
      ['antares', 'epsilon_sco'],
      ['epsilon_sco', 'sargas'],
      ['sargas', 'shaula'],
    ],
  },
];

export const QUIZ_BANK = [
  { id: 1, category: 'Astronomy', difficulty: 'Easy', promptEn: 'Which planet has the largest volcano (Olympus Mons) in the Solar System?', promptTa: 'சூரியக் குடும்பத்தின் மிகப் பெரிய எரிமலை (ஒலிம்பஸ் மான்ஸ்) எந்தக் கோளில் உள்ளது?', optionsEn: ['Venus', 'Mars', 'Jupiter', 'Mercury'], optionsTa: ['வெள்ளி', 'செவ்வாய்', 'வியாழன்', 'புதன்'], correctIndex: 1, explanationEn: 'Olympus Mons on Mars rises ~22 km high, nearly 2.5 times Mount Everest.', explanationTa: 'செவ்வாய் கோளில் உள்ள ஒலிம்பஸ் மான்ஸ் சுமார் 22 கி.மீ உயரம் கொண்டது.' },
  { id: 2, category: 'Astronomy', difficulty: 'Easy', promptEn: "Where did India's Chandrayaan-3 Vikram lander touch down?", promptTa: 'இந்தியாவின் சந்திரயான்-3 விக்ரம் லேண்டர் எங்கு தரையிறங்கியது?', optionsEn: ['Lunar Equator', 'Lunar South Polar Region', 'Dark Side Equator', 'Sea of Tranquility'], optionsTa: ['நிலவின் நடுக்கோடு', 'நிலவின் தென் துருவப் பகுதி', 'வட துருவம்', 'அமைதிக் கடல்'], correctIndex: 1, explanationEn: 'On 23 August 2023, Chandrayaan-3 successfully landed near the lunar south polar region (69.37° S).', explanationTa: 'ஆகஸ்ட் 23, 2023 அன்று நிலவின் தென் துருவப் பகுதியில் வெற்றிகரமாகத் தரையிறங்கியது.' },
  { id: 3, category: 'Astronomy', difficulty: 'Medium', promptEn: 'Approximately how long does sunlight take to travel from the Sun to Earth?', promptTa: 'சூரிய ஒளி பூமியை வந்தடைய தோராயமாக எவ்வளவு நேரம் ஆகும்?', optionsEn: ['1 min 20 sec', '8 min 20 sec', '15 min 10 sec', '24 min 00 sec'], optionsTa: ['1 நி 20 வி', '8 நி 20 வி', '15 நி 10 வி', '24 நி 00 வி'], correctIndex: 1, explanationEn: '1 AU ≈ 149.6 million km; divided by c ≈ 299,792 km/s gives ~499 s (8 min 19–20 sec).', explanationTa: '1 AU தொலைவை ஒளியின் வேகத்தால் வகுக்க சுமார் 499 வினாடிகள் (8 நி 20 வி) கிடைக்கும்.' },
  { id: 4, category: 'Astronomy', difficulty: 'Hard', promptEn: 'What determines the main-sequence lifetime of a star most strongly?', promptTa: 'ஒரு விண்மீனின் முதன்மை வரிசை ஆயுட்காலத்தை மிக அதிகமாகத் தீர்மானிப்பது எது?', optionsEn: ['Orbital speed', 'Stellar mass', 'Distance from Earth', 'Number of planets'], optionsTa: ['சுற்று வேகம்', 'விண்மீனின் நிறை', 'பூமியிலிருந்து தொலைவு', 'கோள்களின் எண்ணிக்கை'], correctIndex: 1, explanationEn: 'More massive stars burn core hydrogen far faster (lifetime ∝ M / L ≈ M⁻²·⁵).', explanationTa: 'நிறை அதிகமுள்ள விண்மீன்கள் எரிபொருளை வேகமாக எரிப்பதால் ஆயுட்காலம் குறைவாக இருக்கும்.' },
  { id: 5, category: 'Mathematics', difficulty: 'Easy', promptEn: 'What is the discriminant of x² − 6x + 9 = 0?', promptTa: 'x² − 6x + 9 = 0 சமன்பாட்டின் தன்மைகாட்டி (Δ) என்ன?', optionsEn: ['−36', '0', '9', '36'], optionsTa: ['−36', '0', '9', '36'], correctIndex: 1, explanationEn: 'Δ = b² − 4ac = (−6)² − 4(1)(9) = 36 − 36 = 0, indicating one repeated real root (x = 3).', explanationTa: 'Δ = (−6)² − 4(1)(9) = 0; எனவே இரு சமமான மெய் மூலங்கள் (x = 3) கிடைக்கும்.' },
  { id: 6, category: 'Mathematics', difficulty: 'Easy', promptEn: 'What is the sum of interior angles of a regular hexagon?', promptTa: 'ஒரு ஒழுங்கு அறுகோணத்தின் உட்கோணங்களின் கூடுதல் என்ன?', optionsEn: ['540°', '600°', '720°', '900°'], optionsTa: ['540°', '600°', '720°', '900°'], correctIndex: 2, explanationEn: '(n − 2) × 180° = (6 − 2) × 180° = 720°.', explanationTa: '(n − 2) × 180° = (6 − 2) × 180° = 720°.' },
  { id: 7, category: 'Mathematics', difficulty: 'Medium', promptEn: 'Evaluate the derivative d/dx (3x⁴ − 2x).', promptTa: 'd/dx (3x⁴ − 2x) வகைக்கெழுவைக் காண்க.', optionsEn: ['12x³ − 2', '12x³ − 2x', '3x³ − 2', '4x³ − 2'], optionsTa: ['12x³ − 2', '12x³ − 2x', '3x³ − 2', '4x³ − 2'], correctIndex: 0, explanationEn: 'Using the power rule d/dx(xⁿ) = n·xⁿ⁻¹ gives 12x³ − 2.', explanationTa: 'அடுக்கு விதிப்படி 12x³ − 2 கிடைக்கிறது.' },
  { id: 8, category: 'Mathematics', difficulty: 'Hard', promptEn: "What is the value of Euler's identity e^(iπ) + 1?", promptTa: 'ஆய்லர் சமன்பாட்டின்படி e^(iπ) + 1 மதிப்பு என்ன?', optionsEn: ['−1', '0', '1', 'i'], optionsTa: ['−1', '0', '1', 'i'], correctIndex: 1, explanationEn: 'Since e^(iπ) = cos(π) + i·sin(π) = −1, adding 1 gives exactly 0.', explanationTa: 'e^(iπ) = −1 என்பதால், −1 + 1 = 0 ஆகும்.' },
  { id: 9, category: 'Physics', difficulty: 'Easy', promptEn: 'What is the SI unit of electric resistance?', promptTa: 'மின்தடையின் SI அலகு என்ன?', optionsEn: ['Volt', 'Ampere', 'Ohm', 'Watt'], optionsTa: ['வோல்ட்', 'ஆம்பியர்', 'ஓம்', 'வாட்'], correctIndex: 2, explanationEn: 'Resistance R = V/I is measured in Ohms (Ω).', explanationTa: 'மின்தடை R = V/I ஓம் (Ω) அலகால் அளக்கப்படுகிறது.' },
  { id: 10, category: 'Physics', difficulty: 'Medium', promptEn: 'If the length of a simple pendulum is quadrupled (4×), how does its period T change?', promptTa: 'தனி ஊசலின் நீளத்தை 4 மடங்காக்கினால் அதன் அலைவு நேரம் (T) எவ்வாறு மாறும்?', optionsEn: ['Halves', 'Doubles (2×)', 'Quadruples (4×)', 'Stays constant'], optionsTa: ['பாதியாகும்', 'இருமடங்காகும் (2×)', 'நான்கு மடங்காகும் (4×)', 'மாறாது'], correctIndex: 1, explanationEn: 'T = 2π√(L/g). Replacing L with 4L gives √4 = 2 times the original period.', explanationTa: 'T = 2π√(L/g) என்பதால் √4 = 2 மடங்காகும்.' },
  { id: 11, category: 'Physics', difficulty: 'Medium', promptEn: 'Which phenomenon causes the sky to appear blue during daytime?', promptTa: 'பகலில் வானம் நீல நிறமாகத் தோன்றக் காரணமான நிகழ்வு எது?', optionsEn: ['Total internal reflection', 'Rayleigh scattering', 'Diffraction', 'Doppler shift'], optionsTa: ['முழு அக எதிரொளிப்பு', 'ராலே சிதறல்', 'விளிம்பு விளைவு', 'டாப்ளர் விளைவு'], correctIndex: 1, explanationEn: 'Shorter blue wavelengths scatter far more strongly (~1/λ⁴) from atmospheric molecules.', explanationTa: 'வளிமண்டல மூலக்கூறுகளால் குறுகிய நீல அலைநீளம் அதிகம் சிதறடிக்கப்படுகிறது.' },
  { id: 12, category: 'Physics', difficulty: 'Hard', promptEn: "What is the escape velocity from Earth's surface (approximately)?", promptTa: 'பூமியின் மேற்பரப்பிலிருந்து விடுபடும் திசைவேகம் (தோராயமாக) என்ன?', optionsEn: ['7.9 km/s', '9.8 km/s', '11.2 km/s', '16.5 km/s'], optionsTa: ['7.9 கி.மீ/வி', '9.8 கி.மீ/வி', '11.2 கி.மீ/வி', '16.5 கி.மீ/வி'], correctIndex: 2, explanationEn: 'v_e = √(2GM/R) ≈ 11.19 km/s (~11.2 km/s).', explanationTa: 'v_e = √(2GM/R) ≈ 11.2 கி.மீ/வி.' },
];

export const PLANETS = [
  { id: 'sun', nameEn: 'Sun', nameTa: 'சூரியன்', orbitRatio: 0, radius: 26, speed: 0, color: '#F59E0B', distanceKm: '0 AU (Center)', diameterKm: '1,392,700 km', tempC: '~5,500 °C (surface)', moons: '0', factEn: 'G-type main-sequence star holding ~99.86% of total Solar System mass.', factTa: 'சூரியக் குடும்பத்தின் மொத்த நிறையில் 99.86% கொண்டுள்ள விண்மீன்.' },
  { id: 'mercury', nameEn: 'Mercury', nameTa: 'புதன்', orbitRatio: 0.25, radius: 6, speed: 3.2, color: '#94A3B8', distanceKm: '57.9M km (0.39 AU)', diameterKm: '4,879 km', tempC: '−180 to 430 °C', moons: '0', factEn: 'Fastest orbiting planet with extreme day-night temperature swings.', factTa: 'மிக வேகமாகச் சுற்றும் கோள்; பகல்-இரவு வெப்பநிலை வேறுபாடு மிக அதிகம்.' },
  { id: 'earth', nameEn: 'Earth', nameTa: 'பூமி', orbitRatio: 0.45, radius: 9, speed: 1.8, color: '#38BDF8', distanceKm: '149.6M km (1.00 AU)', diameterKm: '12,742 km', tempC: '~15 °C avg', moons: '1 (Moon)', factEn: 'Dense liquid-water world shielded by a dipolar magnetosphere.', factTa: 'திரவ நீரும் காந்தப்புலப் பாதுகாப்பும் கொண்ட ஒரே அறியப்பட்ட உயிர்க் கோள்.' },
  { id: 'mars', nameEn: 'Mars', nameTa: 'செவ்வாய்', orbitRatio: 0.66, radius: 7.5, speed: 1.2, color: '#EF4444', distanceKm: '227.9M km (1.52 AU)', diameterKm: '6,779 km', tempC: '−65 °C avg', moons: '2 (Phobos, Deimos)', factEn: 'Home to Olympus Mons and Valles Marineris canyon system.', factTa: 'ஒலிம்பஸ் மான்ஸ் எரிமலை மற்றும் வாலிஸ் மரினெரிஸ் பள்ளத்தாக்கு கொண்ட கோள்.' },
  { id: 'jupiter', nameEn: 'Jupiter', nameTa: 'வியாழன்', orbitRatio: 0.88, radius: 14.5, speed: 0.55, color: '#D97706', distanceKm: '778.5M km (5.20 AU)', diameterKm: '139,820 km', tempC: '−110 °C cloud top', moons: '95 confirmed', factEn: 'Largest gas giant; more massive than all other planets combined.', factTa: 'மிகப் பெரிய வாயுக் கோள்; மற்ற அனைத்துக் கோள்களின் கூட்டு நிறையைவிடப் பெரியது.' },
];

export const PH_SUBSTANCES = [
  { nameEn: 'Battery Acid', nameTa: 'மின்கல அமிலம்', ph: 1.0, formula: 'H₂SO₄', descEn: 'Strongly acidic industrial electrolyte.', descTa: 'மிகவும் வலிமையான அமிலக் கரைசல்.' },
  { nameEn: 'Lemon Juice', nameTa: 'எலுமிச்சை சாறு', ph: 2.2, formula: 'C₆H₈O₇', descEn: 'Citric acid gives sharp sourness.', descTa: 'சிட்ரிக் அமிலம் கொண்ட இயற்கை அமிலம்.' },
  { nameEn: 'Vinegar', nameTa: 'வினிகர்', ph: 3.0, formula: 'CH₃COOH', descEn: 'Dilute acetic acid solution.', descTa: 'அசிட்டிக் அமிலத்தின் நீர்த்த கரைசல்.' },
  { nameEn: 'Black Coffee', nameTa: 'கருப்பு காபி', ph: 5.0, formula: 'Organic acids', descEn: 'Mildly acidic beverage.', descTa: 'மென்மையான அமிலத்தன்மை கொண்டது.' },
  { nameEn: 'Pure Water', nameTa: 'தூய நீர்', ph: 7.0, formula: 'H₂O', descEn: 'Exact balance of [H⁺] and [OH⁻] at 25 °C.', descTa: '25°C-இல் [H⁺] மற்றும் [OH⁻] சமநிலையில் இருக்கும்.' },
  { nameEn: 'Sea Water', nameTa: 'கடல் நீர்', ph: 8.1, formula: 'Dissolved ions', descEn: 'Slightly alkaline ocean water.', descTa: 'லேசான காரத்தன்மை கொண்ட கடல் நீர்.' },
  { nameEn: 'Baking Soda', nameTa: 'சமையல் சோடா', ph: 8.4, formula: 'NaHCO₃', descEn: 'Mild alkaline buffer.', descTa: 'மென்மையான காரக் கரைசல்.' },
  { nameEn: 'Soapy Water', nameTa: 'சோப்பு நீர்', ph: 10.5, formula: 'RCOO⁻Na⁺', descEn: 'Alkaline cleaning solution.', descTa: 'காரத்தன்மை கொண்ட சுத்திகரிப்புக் கரைசல்.' },
  { nameEn: 'Drain Cleaner', nameTa: 'வடிகால் சுத்திகரிப்பான்', ph: 13.5, formula: 'NaOH', descEn: 'Highly caustic strong base.', descTa: 'மிகவும் வலிமையான காரக் கரைசல்.' },
];

export const THEORY_LIBRARY = [
  { id: 'phy_1', category: 'Physics', titleEn: "Newton's Law of Universal Gravitation", titleTa: 'நியூட்டனின் பொது ஈர்ப்பு விதி', formula: 'F = G · (m₁m₂) / r²', summaryEn: 'Every point mass attracts every other point mass proportional to product of masses and inversely proportional to square of distance.', summaryTa: 'இரு நிறைகள் ஒன்றையொன்று அவற்றின் பெருக்கற்பலனுக்கு நேர்விகிதத்திலும் தொலைவின் வர்க்கத்திற்கு எதிர்விகிதத்திலும் ஈர்க்கின்றன.', notesEn: 'G = 6.6743 × 10⁻¹¹ N·m²/kg². Governs orbital trajectories from satellites to galaxies.', notesTa: 'G = 6.6743 × 10⁻¹¹ N·m²/kg². செயற்கைக்கோள் முதல் விண்மீன் திரள்கள் வரை சுற்றுப்பாதையை விளக்குகிறது.', reference: 'MIT OCW 8.01 Classical Mechanics' },
  { id: 'phy_2', category: 'Physics', titleEn: 'Simple Pendulum Period', titleTa: 'தனி ஊசல் அலைவு நேரம்', formula: 'T = 2π √(L / g)', summaryEn: 'For small angular displacements (θ < ~15°), the period of an ideal simple pendulum depends only on length L and gravitational acceleration g.', summaryTa: 'சிறிய கோணங்களில் (θ < ~15°) ஊசலின் அலைவு நேரம் நீளம் L மற்றும் ஈர்ப்பு முடுக்கம் g மட்டுமே சார்ந்தது.', notesEn: 'Independent of bob mass. Frequency f = 1/T Hz.', notesTa: 'குண்டின் நிறையைச் சார்ந்ததல்ல. அதிர்வெண் f = 1/T Hz.', reference: 'Halliday & Resnick — Fundamentals of Physics' },
  { id: 'ast_1', category: 'Astronomy', titleEn: "Kepler's Third Law", titleTa: 'கெப்ளரின் மூன்றாம் விதி', formula: 'T² = (4π² / GM) · a³', summaryEn: "The square of a planet's orbital period is proportional to the cube of its semi-major axis around the central star.", summaryTa: 'ஒரு கோளின் சுற்றுக்காலத்தின் வர்க்கம் அதன் அரை-பெரிய அச்சின் கனத்திற்கு நேர்விகிதத்தில் இருக்கும்.', notesEn: 'In Solar System units (years and AU), T² ≈ a³.', notesTa: 'சூரியக் குடும்ப அலகுகளில் (ஆண்டு மற்றும் AU), T² ≈ a³.', reference: 'NASA Solar System Exploration' },
  { id: 'mat_1', category: 'Mathematics', titleEn: 'Quadratic Formula & Discriminant', titleTa: 'இருபடிச் சூத்திரம் & தன்மைகாட்டி', formula: 'x = (−b ± √(b² − 4ac)) / (2a)', summaryEn: 'Solves ax² + bx + c = 0 for a ≠ 0. Δ = b² − 4ac determines whether roots are real distinct, repeated, or complex conjugates.', summaryTa: 'a ≠ 0 எனில் ax² + bx + c = 0 சமன்பாட்டிற்கான தீர்வு. Δ = b² − 4ac மூலங்களின் தன்மையைக் காட்டுகிறது.', notesEn: 'Vertex sits at x = −b/(2a), the axis of symmetry.', notesTa: 'உச்சி மற்றும் சமச்சீர் அச்சு x = −b/(2a) இல் அமையும்.', reference: 'NCERT Class 10 / 11 Mathematics' },
  { id: 'che_1', category: 'Chemistry', titleEn: 'pH Logarithmic Scale', titleTa: 'pH மடக்கை அளவுகோல்', formula: 'pH = −log₁₀[H⁺]', summaryEn: 'Quantifies acidity or alkalinity as the negative base-10 logarithm of hydrogen ion activity in mol/L.', summaryTa: 'ஹைட்ரஜன் அயனிச் செறிவின் எதிர்மறை பத்து அடிமான மடக்கையே pH எனப்படும்.', notesEn: 'Each unit drop increases [H⁺] concentration by a factor of 10×.', notesTa: 'ஒவ்வொரு 1 அலகு குறைவும் [H⁺] செறிவை 10 மடங்கு அதிகரிக்கும்.', reference: 'IUPAC Gold Book — Definition of pH' },
  { id: 'spc_1', category: 'Space Science', titleEn: 'Tsiolkovsky Rocket Equation', titleTa: 'சியோல்கோவ்ஸ்கி ராக்கெட் சமன்பாடு', formula: 'Δv = vₑ · ln(m₀ / m_f)', summaryEn: 'Calculates maximum velocity change of a rocket expelling propellant at exhaust velocity vₑ from initial mass m₀ to final dry mass m_f.', summaryTa: 'எரிபொருள் வெளியேறும் வேகம் vₑ கொண்டு ராக்கெட்டின் அதிகபட்ச வேக மாற்றத்தைக் கணக்கிடுகிறது.', notesEn: 'Explains why multi-stage rockets shed empty tanks to reach orbit efficiently.', notesTa: 'பல நிலை ராக்கெட்டுகள் காலியான தொட்டிகளை ஏன் கழற்றி விடுகின்றன என்பதை விளக்குகிறது.', reference: 'NASA Glenn Research Center — Ideal Rocket Equation' },
  { id: 'res_1', category: 'Research Methodology', titleEn: 'Scientific Method & Reproducibility', titleTa: 'அறிவியல் முறை மற்றும் மீள்தன்மை', formula: 'Observe → Hypothesize → Test → Analyze → Peer Review', summaryEn: 'Structured evidence-driven cycle requiring falsifiable hypotheses, controlled variables, uncertainty analysis, and transparent citations.', summaryTa: 'சோதிக்கக்கூடிய கருதுகோள், கட்டுப்படுத்தப்பட்ட மாறிகள் மற்றும் ஆதாரப்பூர்வமான தரவுப் பகுப்பாய்வு கொண்ட ஆய்வுச் சுழற்சி.', notesEn: 'Always distinguish correlation from causation and archive raw data checksums.', notesTa: 'தொடர்பையும் காரணத்தையும் வேறுபடுத்திக் காண்பதும் மூலத் தரவுகளைப் பாதுகாப்பதும் அவசியம்.', reference: 'National Academies — Responsible Conduct of Research' },
];

export const INITIAL_EVENTS = [
  { id: 1, titleEn: 'National Mathematics Day', titleTa: 'தேசிய கணித தினம்', descriptionEn: 'Annual celebration honoring Srinivasa Ramanujan (born 22 December 1887). Special problem-solving colloquium and analytical puzzles.', descriptionTa: 'ஸ்ரீனிவாச ராமானுஜன் (டிசம்பர் 22, 1887) பிறந்தநாள் நினைவு. சிறப்பு கணித வினாடிவினா மற்றும் ஆய்வுக் கருத்தரங்கு.', category: 'Mathematics', month: 12, dayOfMonth: 22, durationDays: 1, isRecurringAnnual: true },
  { id: 2, titleEn: 'National Science Day', titleTa: 'தேசிய அறிவியல் தினம்', descriptionEn: "Commemorating Sir C. V. Raman's discovery of the Raman Effect (28 February 1928). Lab demonstrations and research poster sessions.", descriptionTa: 'சர் சி.வி. ராமன் அவர்களின் ராமன் விளைவு கண்டுபிடிப்பை (பிப்ரவரி 28, 1928) நினைவுகூரும் அறிவியல் கண்காட்சி.', category: 'Science', month: 2, dayOfMonth: 28, durationDays: 1, isRecurringAnnual: true },
  { id: 3, titleEn: 'National Space Day (India)', titleTa: 'தேசிய விண்வெளி தினம் (இந்தியா)', descriptionEn: "Celebrating Chandrayaan-3's historic lunar south-pole landing on 23 August 2023. Orbital mechanics briefing and sky-watch orientation.", descriptionTa: 'சந்திரயான்-3 நிலவின் தென் துருவத்தில் தரையிறங்கிய வரலாற்றுச் சாதனையை (ஆகஸ்ட் 23, 2023) கொண்டாடும் நாள்.', category: 'Astronomy', month: 8, dayOfMonth: 23, durationDays: 1, isRecurringAnnual: true },
  { id: 4, titleEn: 'World Space Week', titleTa: 'உலக விண்வெளி வாரம்', descriptionEn: 'UN-declared global celebration of space science and technology observed annually from 4 October to 10 October.', descriptionTa: 'அக்டோபர் 4 முதல் அக்டோபர் 10 வரை ஆண்டுதோறும் உலகளவில் கொண்டாடப்படும் விண்வெளி அறிவியல் வாரம்.', category: 'Space Science', month: 10, dayOfMonth: 4, durationDays: 7, isRecurringAnnual: true },
];

export const INITIAL_MYTHS = [
  { id: 1, category: 'Astronomy', mythEn: 'The Great Wall of China is easily visible from the Moon with the naked eye.', mythTa: 'சீனப் பெருஞ்சுவரை நிலவில் இருந்து வெறும் கண்ணால் எளிதில் பார்க்க முடியும்.', factEn: 'False — Even from low Earth orbit, it is barely distinguishable without optical magnification.', factTa: 'தவறு — தாழ்வான பூமி சுற்றுப்பாதையில் இருந்தே உருப்பெருக்கி இன்றி அதைக் காண்பது மிகவும் கடினம்.', explanationEn: 'The wall is very long, but only ~5–10 m wide and shares the color of surrounding terrain. From 384,400 km away on the Moon, resolving it requires extreme telescope optics.', explanationTa: 'பெருஞ்சுவர் நீளமாக இருந்தாலும் 5–10 மீ அகலமே கொண்டது; நிலவின் 384,400 கி.மீ தொலைவிலிருந்து அதைக் காண சக்திவாய்ந்த தொலைநோக்கி தேவை.', reference: 'NASA Earth Observatory / Apollo Astronaut Reports', submittedBy: 'SAM Research Desk', status: 'APPROVED' },
  { id: 2, category: 'Astronomy', mythEn: "Earth's seasons happen because Earth is closer to the Sun in summer.", mythTa: 'கோடைகாலத்தில் பூமி சூரியனுக்கு மிக அருகில் இருப்பதால்தான் பருவக்காலங்கள் உருவாகின்றன.', factEn: "False — Seasons are caused by Earth's 23.44° axial tilt.", factTa: 'தவறு — பூமியின் அச்சு 23.44° சாய்ந்திருப்பதே பருவக்காலங்களுக்குக் காரணம்.', explanationEn: 'Earth actually reaches perihelion (closest point to the Sun) in early January during Northern Hemisphere winter. Axial tilt changes solar incidence angle and daylight length.', explanationTa: 'பூமி ஜனவரி தொடக்கத்திலேயே சூரியனுக்கு அருகில் (Perihelion) வருகிறது. அச்சுச் சாய்வின் காரணமாகவே சூரிய ஒளிக் கோணமும் பகல் நேர அளவும் மாறுகின்றன.', reference: 'NASA Space Place — What Causes the Seasons?', submittedBy: 'SAM Research Desk', status: 'APPROVED' },
  { id: 3, category: 'Physics', mythEn: 'Heavier objects always fall faster than lighter objects in a vacuum.', mythTa: 'வெற்றிடத்தில் கனமான பொருட்கள் லேசான பொருட்களைவிட எப்போதும் வேகமாக விழும்.', factEn: 'False — In a vacuum, all objects fall with identical gravitational acceleration (g ≈ 9.81 m/s²).', factTa: 'தவறு — வெற்றிடத்தில் அனைத்துப் பொருட்களும் ஒரே ஈர்ப்பு முடுக்கத்துடன் (g ≈ 9.81 m/s²) விழும்.', explanationEn: 'Air resistance slows lighter/broader shapes like feathers. Apollo 15 astronaut David Scott dropped a hammer and a falcon feather on the airless Moon and both struck simultaneously.', explanationTa: 'காற்றின் தடையே இறகுகளை மெதுவாக்குகிறது. காற்றில்லாத நிலவில் அப்போலோ 15 ஆய்வில் சுத்தியலும் இறகும் ஒரே நேரத்தில் தரையைத் தொட்டன.', reference: 'NASA Apollo 15 Hammer-Feather Experiment (1971)', submittedBy: 'SAM Research Desk', status: 'APPROVED' },
  { id: 4, category: 'Mathematics', mythEn: 'Division by zero equals infinity.', mythTa: 'பூஜ்ஜியத்தால் வகுத்தால் அதன் விடை முடிவிலி (∞) ஆகும்.', factEn: 'False — In standard real arithmetic, division by zero is undefined.', factTa: 'தவறு — சாதாரண மெய்யெண் கணிதத்தில் பூஜ்ஜியத்தால் வகுத்தல் வரையறுக்கப்படாதது.', explanationEn: 'If x/0 = k held, then 0 × k = x would have to be true for nonzero x, contradicting 0 × k = 0. Limits approaching 0 can diverge to +∞ or −∞ from opposite sides.', explanationTa: 'x/0 = k எனில் 0 × k = x என்று வரவேண்டும்; ஆனால் 0 × k எப்போதும் 0 என்பதால் முரண்பாடு ஏற்படுகிறது. இரு பக்க எல்லைகளும் வெவ்வேறு மதிப்புகளைத் தரும்.', reference: 'MIT OpenCourseWare — Single Variable Calculus', submittedBy: 'SAM Research Desk', status: 'APPROVED' },
];

export const SUPABASE_SCHEMA_SQL = `-- SAM CLUB Official Members Portal — Production Supabase Schema
-- Run in Supabase SQL Editor (PostgreSQL 15+)

create extension if not exists pgcrypto;

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  login_id text unique not null,
  full_name text not null,
  role text not null check (role in ('ADMIN','STUDENT')) default 'STUDENT',
  designation text default 'Student Researcher',
  is_active boolean not null default true,
  created_at timestamptz not null default now()
);

create table if not exists public.research_reports (
  id bigint generated always as identity primary key,
  archive_code text unique not null,
  title text not null,
  summary text not null,
  content text not null,
  author_id uuid references public.profiles(id),
  category text not null,
  sha256_hash text not null,
  published_at timestamptz not null default now()
);

create or replace function public.block_report_mutation()
returns trigger language plpgsql as $$
begin
  raise exception 'Weekend research reports are permanently archived and immutable.';
end;
$$;

drop trigger if exists trg_block_report_delete on public.research_reports;
create trigger trg_block_report_delete before delete on public.research_reports
  for each row execute function public.block_report_mutation();

drop trigger if exists trg_block_report_update on public.research_reports;
create trigger trg_block_report_update before update on public.research_reports
  for each row execute function public.block_report_mutation();

-- See /supabase/migrations/schema.sql in the project folder for the complete migration.`;
