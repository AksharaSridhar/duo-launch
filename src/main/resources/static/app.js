const words = {
  en: {
    other: 'தமிழ்', records: 'Records', products: 'Products', salesToday: 'Sales today', spentToday: 'Spent today',
    whatHappened: 'What did you sell, make or buy today?',
    example: 'Sold 2 crochet bags for ₹900, bought 3 balls of yarn for ₹300',
    next: 'Next', isThisRight: 'Did I get this right?', cancel: 'Cancel', save: 'Save', recent: 'Recent records',
    SALE: 'Sold', PURCHASE: 'Bought', MADE: 'Made', chooseType: 'Sold, bought or made?', product: 'Product',
    chooseProduct: 'Which product?', item: 'What did you buy?', quantity: 'How many?', amount: 'Amount (₹)',
    customer: 'Who bought? (optional)', owed: 'Still to pay (₹)', owes: 'owes', PAYMENT: 'Got paid',
    whoPaid: 'Who paid you?', chooseCustomer: 'Choose who', toCollect: 'Money to collect', gotPaid: 'Got paid', paidBack: 'Paid back',
    checkPayment: 'A payment must come from someone who owes you, and be no more than they owe.',
    remove: 'Remove this line', addProduct: 'Add product', editProduct: 'Change this product',
    name: 'Product name', tamilName: 'Name in Tamil (optional)', price: 'Selling price (₹)',
    cost: 'Cost to make (₹)', stock: 'In stock', edit: 'Change', saved: 'Saved',
    noEntries: 'No records yet', noProducts: 'Add the things you sell, with the price and cost of each one.',
    profitEach: 'Profit on each', checkStock: 'Please count your stock',
    fillIn: 'Please fill in the highlighted boxes.', duplicate: 'You already have a product with this name.',
    failed: 'That did not work. Please try again.', kg: 'kg', g: 'g', litre: 'litre', packet: 'packets', piece: 'pieces',
    metre: 'metres', ball: 'balls', pair: 'pairs', box: 'boxes', bottle: 'bottles', set: 'sets', date: 'Day',
    profile: 'Profile', logIn: 'Log in', signUp: 'Create account', newHere: 'I am new here',
    haveAccount: 'I have an account', yourName: 'Your name', businessName: 'Business name',
    mobile: 'Mobile number', pinLogIn: '6-digit PIN', pinSignUp: 'Choose a 6-digit PIN',
    private: 'Other owners cannot see your records. Never tell anyone your PIN.', yourDetails: 'Your details',
    changePin: 'Change PIN', currentPin: 'Current PIN', newPin: 'New 6-digit PIN', logout: 'Log out',
    badMobile: 'Enter a 10-digit mobile number.', badPin: 'The PIN must be 6 numbers.',
    weakPin: 'That PIN is easy to guess. Choose another.', wrongLogin: 'The mobile number or PIN is wrong.',
    wrongPin: 'The current PIN is wrong.', locked: 'Too many wrong PINs. Try again in 15 minutes.',
    mobileTaken: 'This number already has an account. Please log in.', logInAgain: 'Please log in again.',
    collapse: 'Collapse menu', expand: 'Open menu',
    speak: 'Speak', stop: 'Stop', writing: 'Writing it down…',
    micBlocked: 'To speak, allow the microphone for this site. You can also type.',
    micMissing: 'No microphone was found. Please type instead.',
    voiceNeedsSecure: 'Voice needs a secure (https) link on this phone. Please type for now.',
    voiceOff: 'Voice is not available right now. Please type.',
    voiceUnclear: 'That was not clear enough to write down. Please try again.',
    voiceSilent: 'Nothing was heard. Tap Speak and talk close to the phone.',
    toDark: 'Switch to dark mode', toLight: 'Switch to light mode',
    headline: 'Tell it what you sold. See what you earned.',
    lead: 'Write about your day in Tamil or English, and Duo Launch keeps the accounts for your small business. Snacks, crochet, tailoring: whatever you make and sell.',
    howTitle: 'One sentence becomes your accounts',
    step1Title: 'Write about your day', step1: 'Just like “Sold 2 crochet bags for ₹900”.',
    step2Title: 'Check what it understood', step2: 'Nothing is saved until you say it is right.',
    step3Title: 'See how you are doing', step3: 'Sales, spending, stock, and the profit on each thing you sell.',
    exampleSold: 'Crochet bag', exampleSoldDetail: 'Sold · 2', exampleBought: 'Yarn', exampleBoughtDetail: 'Bought · 3 balls'
  },
  ta: {
    other: 'English', records: 'பதிவுகள்', products: 'பொருட்கள்', salesToday: 'இன்றைய விற்பனை', spentToday: 'இன்றைய செலவு',
    whatHappened: 'இன்று என்ன விற்றீர்கள், செய்தீர்கள், வாங்கினீர்கள்?',
    example: '2 குரோஷே பை 900 ரூபாய்க்கு விற்றேன், 3 பந்து நூல் 300 ரூபாய்க்கு வாங்கினேன்',
    next: 'அடுத்து', isThisRight: 'இது சரியா?', cancel: 'வேண்டாம்', save: 'சேமி', recent: 'சமீபத்திய பதிவுகள்',
    SALE: 'விற்றது', PURCHASE: 'வாங்கியது', MADE: 'செய்தது', chooseType: 'விற்றதா, வாங்கியதா, செய்ததா?', product: 'பொருள்',
    chooseProduct: 'எந்தப் பொருள்?', item: 'என்ன வாங்கினீர்கள்?', quantity: 'எத்தனை?', amount: 'தொகை (₹)',
    customer: 'யார் வாங்கினார்? (விருப்பம்)', owed: 'இன்னும் தர வேண்டியது (₹)', owes: 'தர வேண்டியது',
    PAYMENT: 'பணம் வந்தது', whoPaid: 'யார் கொடுத்தார்?', chooseCustomer: 'யார் என்று தேர்ந்தெடுக்கவும்', toCollect: 'வர வேண்டிய பணம்', gotPaid: 'பணம் வந்தது',
    paidBack: 'திருப்பிக் கொடுத்தது',
    checkPayment: 'பணம் தர வேண்டியவரிடமிருந்து மட்டுமே, அவர் தர வேண்டிய தொகைக்குள் இருக்க வேண்டும்.',
    remove: 'இதை நீக்கு', addProduct: 'பொருளைச் சேர்க்கவும்', editProduct: 'பொருளை மாற்றவும்',
    name: 'பொருளின் பெயர்', tamilName: 'தமிழில் பெயர் (விருப்பம்)', price: 'விற்கும் விலை (₹)',
    cost: 'செய்யும் செலவு (₹)', stock: 'கையிருப்பு', edit: 'மாற்று', saved: 'சேமிக்கப்பட்டது',
    noEntries: 'இன்னும் பதிவுகள் இல்லை', noProducts: 'நீங்கள் விற்கும் பொருட்களை, ஒவ்வொன்றின் விலை மற்றும் செலவுடன் சேர்க்கவும்.',
    profitEach: 'ஒன்றுக்கு லாபம்', checkStock: 'கையிருப்பை எண்ணிப் பார்க்கவும்',
    fillIn: 'வண்ணமிட்ட இடங்களை நிரப்பவும்.', duplicate: 'இந்தப் பெயரில் ஏற்கனவே ஒரு பொருள் உள்ளது.',
    failed: 'சேமிக்க முடியவில்லை. மீண்டும் முயலவும்.', kg: 'கிலோ', g: 'கிராம்', litre: 'லிட்டர்', packet: 'பாக்கெட்', piece: 'துண்டு',
    metre: 'மீட்டர்', ball: 'பந்து', pair: 'ஜோடி', box: 'பெட்டி', bottle: 'பாட்டில்', set: 'செட்', date: 'நாள்',
    profile: 'சுயவிவரம்', logIn: 'உள்நுழை', signUp: 'கணக்கைத் தொடங்கு', newHere: 'நான் புதியவர்',
    haveAccount: 'கணக்கு உள்ளது', yourName: 'உங்கள் பெயர்', businessName: 'தொழிலின் பெயர்',
    mobile: 'மொபைல் எண்', pinLogIn: '6 இலக்க PIN', pinSignUp: '6 இலக்க PIN ஒன்றைத் தேர்ந்தெடுக்கவும்',
    private: 'மற்ற உரிமையாளர்கள் உங்கள் பதிவுகளைப் பார்க்க முடியாது. PIN-ஐ யாரிடமும் சொல்லாதீர்கள்.', yourDetails: 'உங்கள் விவரங்கள்',
    changePin: 'PIN-ஐ மாற்று', currentPin: 'இப்போதைய PIN', newPin: 'புதிய 6 இலக்க PIN', logout: 'வெளியேறு',
    badMobile: '10 இலக்க மொபைல் எண்ணை உள்ளிடவும்.', badPin: 'PIN 6 எண்களாக இருக்க வேண்டும்.',
    weakPin: 'இந்த PIN-ஐ எளிதில் ஊகிக்கலாம். வேறொன்றைத் தேர்ந்தெடுக்கவும்.', wrongLogin: 'மொபைல் எண் அல்லது PIN தவறு.',
    wrongPin: 'இப்போதைய PIN தவறு.', locked: 'பலமுறை தவறான PIN. 15 நிமிடங்கள் கழித்து முயலவும்.',
    mobileTaken: 'இந்த எண்ணுக்கு ஏற்கனவே கணக்கு உள்ளது. உள்நுழையவும்.', logInAgain: 'மீண்டும் உள்நுழையவும்.',
    collapse: 'மெனுவைச் சுருக்கு', expand: 'மெனுவை விரி',
    speak: 'பேசுங்கள்', stop: 'நிறுத்து', writing: 'எழுதுகிறேன்…',
    micBlocked: 'பேச, இந்தத் தளத்துக்கு மைக்கை அனுமதிக்கவும். தட்டச்சும் செய்யலாம்.',
    micMissing: 'மைக் கிடைக்கவில்லை. தட்டச்சு செய்யவும்.',
    voiceNeedsSecure: 'இந்த போனில் குரலுக்கு பாதுகாப்பான (https) இணைப்பு தேவை. இப்போதைக்கு தட்டச்சு செய்யவும்.',
    voiceOff: 'இப்போது குரல் வசதி இல்லை. தட்டச்சு செய்யவும்.',
    voiceUnclear: 'தெளிவாகக் கேட்கவில்லை. மீண்டும் முயலவும்.',
    voiceSilent: 'எதுவும் கேட்கவில்லை. பேசுங்கள் அழுத்தி, போனின் அருகில் பேசவும்.',
    toDark: 'இருள் நிறத்துக்கு மாற்று', toLight: 'வெளிர் நிறத்துக்கு மாற்று',
    headline: 'விற்றதைச் சொல்லுங்கள். லாபத்தைப் பாருங்கள்.',
    lead: 'உங்கள் நாளைப் பற்றி தமிழிலோ ஆங்கிலத்திலோ எழுதுங்கள். உங்கள் சிறுதொழிலின் கணக்கை Duo Launch பார்த்துக்கொள்ளும். தின்பண்டம், குரோஷே, தையல் என எதுவாக இருந்தாலும் சரி.',
    howTitle: 'ஒரு வரி, உங்கள் கணக்காக மாறும்',
    step1Title: 'உங்கள் நாளைப் பற்றி எழுதுங்கள்', step1: '“2 குரோஷே பை 900 ரூபாய்க்கு விற்றேன்” என்பது போல.',
    step2Title: 'புரிந்துகொண்டதைச் சரிபாருங்கள்', step2: 'நீங்கள் சரி என்று சொல்லும் வரை எதுவும் சேமிக்கப்படாது.',
    step3Title: 'தொழில் எப்படி நடக்கிறது என்று பாருங்கள்', step3: 'விற்பனை, செலவு, கையிருப்பு, ஒவ்வொரு பொருளின் லாபம்.',
    exampleSold: 'குரோஷே பை', exampleSoldDetail: 'விற்றது · 2', exampleBought: 'நூல்', exampleBoughtDetail: 'வாங்கியது · 3 பந்து'
  }
};

const $ = id => document.getElementById(id);
const t = key => words[language][key];
const rupees = value => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', minimumFractionDigits: 0, maximumFractionDigits: 2 }).format(value);

const day = date => new Date(date + 'T00:00').toLocaleDateString(language === 'ta' ? 'ta-IN' : 'en-IN', { day: 'numeric', month: 'short' });

let language = localStorage.getItem('language') === 'en' ? 'en' : 'ta';
let products = [];
let entries = [];
let owed = [];
let drafts = [];
let originalText = '';
let editing = null;
let adding = false;
let account = null;
let signingUp = false;

// Voice: 'idle', 'recording' while she speaks, or 'writing' while the words come back.
let voiceReady = false;
let voiceState = 'idle';
let recorder = null;
let recordingStarted = 0;
let recordingTimer;
// Sarvam takes up to 30 seconds, so stop a little before.
const MAX_SECONDS = 25;
// Sarvam writes something even for silence ("ஆமாம்"), so a recording this quiet is never sent.
const SPEECH_LEVEL = 0.02;

function element(tag, properties = {}, ...children) {
  const node = Object.assign(document.createElement(tag), properties);
  node.append(...children);
  return node;
}

async function api(path, body, method = body ? 'POST' : 'GET') {
  // Logging out clears this cookie, and any GET brings a new one. Without it, changes are refused.
  if (method !== 'GET' && !document.cookie.includes('XSRF-TOKEN=')) await fetch('/api/account');
  // A recording goes as a form, so the browser sets its own Content-Type.
  const isForm = body instanceof FormData;
  const response = await fetch('/api/' + path, {
    method,
    headers: {
      ...(body && !isForm && { 'Content-Type': 'application/json' }),
      ...(method !== 'GET' && { 'X-XSRF-TOKEN': document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/)?.[1] ?? '' })
    },
    body: isForm ? body : body && JSON.stringify(body)
  });
  if (!response.ok) throw Object.assign(new Error('Request failed'), { status: response.status });
  return response.status === 204 ? null : response.json();
}

let noticeTimer;

/** Good news leaves by itself. Anything she must act on stays until she taps it or tries again. */
function notice(key) {
  clearTimeout(noticeTimer);
  $('notice').hidden = !key;
  $('notice').textContent = key ? t(key) : '';
  if (key === 'saved') noticeTimer = setTimeout(notice, 3000);
}

/** Stops double taps from saving twice, and shows any failure. `messages` maps an HTTP status to its text. */
async function submit(form, action, messages = {}) {
  const buttons = form.querySelectorAll('button');
  buttons.forEach(button => button.disabled = true);
  notice();
  try {
    await action();
  } catch (error) {
    console.error(error);
    if (error.status === 401 && account) {
      signedOut();
      goToAccess(false);
      notice('logInAgain');
    } else {
      notice(messages[error.status] ?? 'failed');
    }
  } finally {
    buttons.forEach(button => button.disabled = false);
  }
}

function productName(product) {
  return language === 'ta' && product.tamilName || product.name;
}

function drawTheme() {
  const dark = document.documentElement.dataset.theme === 'dark';
  $('theme').textContent = dark ? '☀' : '☾';
  $('theme').title = t(dark ? 'toLight' : 'toDark');
  $('theme').setAttribute('aria-label', $('theme').title);
}

function show(view) {
  if (document.body.dataset.view !== view) scrollTo({ top: 0, behavior: 'instant' });
  document.body.dataset.view = view;
  for (const name of ['welcome', 'records', 'products', 'profile']) $(name).hidden = name !== view;
  document.querySelectorAll('nav button').forEach(button =>
    button.toggleAttribute('aria-current', button.dataset.view === view));
}

function translate() {
  document.documentElement.lang = language;
  document.querySelectorAll('[data-t]').forEach(node => node.textContent = t(node.dataset.t));
  $('language').textContent = language === 'ta' ? 'EN' : 'அ';
  $('language').title = t('other');
  $('language').setAttribute('aria-label', t('other'));
  drawTheme();
  drawMenu();
  drawAccess();
  $('text').placeholder = t('example');
  drawMic();
  drawProducts();
  drawEntries();
  drawOwed();
  drawDrafts();
}

/** The arrow says what it does in a hint. Collapsed, the icons lose their words, so they get hints too. */
function drawMenu() {
  const open = document.documentElement.dataset.menu !== 'collapsed';
  const hint = t(open ? 'collapse' : 'expand');
  $('collapse').dataset.hint = hint;
  $('collapse').setAttribute('aria-label', hint);
  $('collapse').setAttribute('aria-expanded', open);
  document.querySelectorAll('nav button').forEach(button => button.dataset.hint = open ? '' : t(button.dataset.view));
}

function drawAccess() {
  const form = $('access');
  $('signUpOnly').hidden = !signingUp;
  for (const name of ['name', 'businessName']) form.elements[name].disabled = !signingUp;
  form.elements.pin.autocomplete = signingUp ? 'new-password' : 'current-password';
  $('accessTitle').textContent = $('accessButton').textContent = t(signingUp ? 'signUp' : 'logIn');
  $('pinLabel').textContent = t(signingUp ? 'pinSignUp' : 'pinLogIn');
  $('switchAccess').textContent = t(signingUp ? 'haveAccount' : 'newHere');
}

/** Her business name heads every page once she is logged in. */
function drawBusiness() {
  const name = account?.businessName;
  $('business').hidden = !name;
  $('businessTitle').textContent = name ?? '';
  // A Tamil letter can be several characters, so take the first whole one.
  $('badge').textContent = name ? [...new Intl.Segmenter('ta').segment(name)][0].segment.toUpperCase() : '';
}

/** Brings the login or sign-up form into view, ready to type in. */
function goToAccess(asNew) {
  signingUp = asNew;
  drawAccess();
  $('enter').scrollIntoView();
  $('access').elements[asNew ? 'name' : 'mobile'].focus({ preventScroll: true });
}

function fillProfile() {
  drawBusiness();
  $('details').elements.name.value = account.name;
  $('details').elements.businessName.value = account.businessName;
  $('myMobile').textContent = account.mobile;
}

async function signedIn(details) {
  account = details;
  fillProfile();
  await refresh();
  document.querySelector('nav').hidden = false;
  show(products.length ? 'records' : 'products');
  api('voice').then(status => voiceReady = status.ready, () => voiceReady = false).finally(drawMic);
}

/** Clears everything from the page, so the next person on this phone sees none of it. */
function signedOut() {
  stopRecording(false);
  voiceReady = false;
  account = null;
  products = [];
  entries = [];
  drafts = [];
  originalText = '';
  signingUp = false;
  document.querySelectorAll('form').forEach(form => form.reset());
  for (const id of ['sales', 'spending', 'myMobile']) $(id).textContent = '';
  editProduct(null);
  drawBusiness();
  translate();
  document.querySelector('nav').hidden = true;
  show('welcome');
}

const isPin = value => /^[0-9]{6}$/.test(value);

async function refresh() {
  const [productList, entryList, today, owedList] = await Promise.all([api('products'), api('entries'),
    api('entries/today'), api('entries/owed')]);
  products = productList;
  entries = entryList;
  owed = owedList;
  drawOwed();
  $('sales').textContent = rupees(today.sales);
  $('spending').textContent = rupees(today.spending);
  drawProducts();
  drawEntries();
}

/** The form stays out of the way unless she is adding or changing something, or has no products yet. */
function drawProductForm() {
  const open = editing || adding || !products.length;
  $('product').hidden = !open;
  $('newProduct').hidden = !!open;
  $('newProduct').textContent = '+ ' + t('addProduct');
  $('cancelProduct').hidden = !products.length;
  $('productTitle').textContent = t(editing ? 'editProduct' : 'addProduct');
}

function drawProducts() {
  drawProductForm();
  $('productList').replaceChildren(...products.map(product => element('li', {},
    element('div', {},
      element('strong', { textContent: productName(product) }),
      element('small', { textContent: `${t('profitEach')}: ${rupees(product.price - product.cost)}` }),
      element('small', { textContent: `${t('stock')}: ${product.stock}${product.stock < 0 ? ' · ' + t('checkStock') : ''}` })),
    element('button', { type: 'button', textContent: t('edit'), onclick: () => editProduct(product) }))));
  if (!products.length) $('productList').append(element('li', { className: 'empty', textContent: t('noProducts') }));
}

function drawEntries() {
  $('entries').replaceChildren(...entries.map(entry => {
    const amount = [entry.quantity, entry.unit && (t(entry.unit) || entry.unit)].filter(part => part != null).join(' ');
    const product = products.find(candidate => candidate.name === entry.itemName);
    return element('li', {},
      element('div', {},
        element('strong', { textContent: product && entry.type !== 'PURCHASE' ? productName(product) : entry.itemName }),
        element('small', { textContent: [t(entry.type), amount, day(entry.entryDate)].filter(Boolean).join(' · ') }),
        entry.type !== 'PAYMENT' && (entry.customer || entry.owed) ? element('small', { textContent: [entry.customer,
          entry.owed ? `${t('owes')} ${rupees(entry.owed)}` : ''].filter(Boolean).join(' · ') }) : ''),
      element('span', { className: 'money', textContent: entry.amount == null ? '' : (entry.type === 'PURCHASE' ? '−' : '+') + rupees(entry.amount) }));
  }));
  if (!entries.length) $('entries').append(element('li', { className: 'empty', textContent: t('noEntries') }));
}

function field(label, control) {
  return element('label', {}, element('span', { textContent: label }), control);
}

function numberInput(draft, key, min) {
  return element('input', {
    type: 'number', inputMode: 'decimal', min, step: 'any', value: draft[key] ?? '',
    oninput: event => {
      draft[key] = event.target.value === '' ? null : Number(event.target.value);
      if (key === 'amount') draft.amountTyped = true;
      if (key === 'quantity') suggestAmount(draft);
      event.target.classList.remove('ask');
    }
  });
}

/** Fills in price × quantity after a correction, unless she gave an amount herself. */
function suggestAmount(draft) {
  const product = products.find(candidate => candidate.id === draft.productId);
  if (draft.type !== 'SALE' || draft.amountTyped || !product || !draft.quantity) return;
  draft.amount = Math.round(product.price * draft.quantity * 100) / 100;
  if (draft.amountInput) {
    draft.amountInput.value = draft.amount;
    draft.amountInput.classList.remove('ask');
  }
}

function select(value, prompt, options, onchange) {
  const control = element('select', { onchange },
    element('option', { value: '', textContent: prompt }),
    ...options.map(([optionValue, text]) => element('option', { value: optionValue, textContent: text })));
  control.value = value ?? '';
  return control;
}

function drawDrafts() {
  $('check').hidden = !drafts.length;
  $('message').hidden = !!drafts.length;
  $('lines').replaceChildren(...drafts.map(draft => {
    const type = select(draft.type, t('chooseType'), ['SALE', 'PURCHASE', 'MADE', 'PAYMENT'].map(key => [key, t(key)]), event => {
      draft.type = event.target.value || null;
      suggestAmount(draft);
      drawDrafts();
    });
    const heading = element('div', { className: 'row' }, type);
    const line = element('div', { className: 'line' }, heading);
    type.setAttribute('aria-label', t('chooseType'));
    if (!draft.type) type.classList.add('ask');

    if (draft.type === 'PAYMENT') {
      // Only someone who owes her can pay, so she picks from them. The name she said may be in another script.
      const known = owed.find(entry => owedBy(draft.customer) && entry.customer.toLowerCase().trim().replace(/\s+/g, ' ')
        === draft.customer.toLowerCase().trim().replace(/\s+/g, ' '));
      if (!known && draft.customer) draft.heard = draft.customer;
      const payer = select(known?.customer ?? (owed.length === 1 && draft.heard ? owed[0].customer : null), t('chooseCustomer'),
        owed.map(entry => [entry.customer, `${entry.customer} · ${t('owes')} ${rupees(entry.amount)}`]), event => {
          draft.customer = event.target.value || null;
          drawDrafts();
        });
      draft.customer = payer.value || null;
      payer.classList.toggle('ask', !draft.customer);
      heading.append(field(draft.heard && !known ? `${t('whoPaid')} “${draft.heard}”` : t('whoPaid'), payer));
      draft.amountInput = numberInput(draft, 'amount', 0);
      draft.amountInput.classList.toggle('ask', !(draft.amount > 0) || draft.amount > owedBy(draft.customer));
      line.append(element('div', { className: 'row' }, field(t('amount'), draft.amountInput)), dateRow(draft),
        removeButton(draft));
      return line;
    }

    if (draft.type === 'PURCHASE') {
      const item = element('input', { value: draft.itemName ?? '', maxLength: 200, oninput: event => {
        draft.itemName = event.target.value;
        event.target.classList.remove('ask');
      } });
      item.classList.toggle('ask', !draft.itemName?.trim());
      heading.append(field(t('item'), item));
    } else {
      const product = select(draft.productId, t('chooseProduct'), products.map(p => [p.id, productName(p)]), event => {
        draft.productId = Number(event.target.value) || null;
        suggestAmount(draft);
        drawDrafts();
      });
      product.classList.toggle('ask', !draft.productId);
      const heard = !draft.productId && draft.itemName ? `${t('product')}: “${draft.itemName}”` : t('product');
      heading.append(field(heard, product));
    }

    const quantity = numberInput(draft, 'quantity', 0);
    quantity.classList.toggle('ask', draft.type !== 'PURCHASE' && !draft.quantity);
    const row = element('div', { className: 'row' }, field(t('quantity') + (draft.unit ? ` (${t(draft.unit) || draft.unit})` : ''), quantity));
    draft.amountInput = null;
    if (draft.type !== 'MADE') {
      draft.amountInput = numberInput(draft, 'amount', 0);
      draft.amountInput.classList.toggle('ask', draft.amount == null);
      row.append(field(t('amount'), draft.amountInput));
    }
    line.append(row);
    if (draft.type === 'SALE') {
      const customer = element('input', { value: draft.customer ?? '', maxLength: 100, autocomplete: 'off',
        oninput: event => { draft.customer = event.target.value; } });
      const owed = numberInput(draft, 'owed', 0);
      owed.classList.toggle('ask', draft.owed != null && draft.amount != null && draft.owed > draft.amount);
      line.append(element('div', { className: 'row' }, field(t('customer'), customer), field(t('owed'), owed)));
    }
    line.append(dateRow(draft), removeButton(draft));
    return line;
  }));
}

function dateRow(draft) {
  const date = element('input', { type: 'date', value: draft.entryDate ?? isoDay(0), max: isoDay(0), min: isoDay(-31),
    required: true, onchange: event => { draft.entryDate = event.target.value || null; } });
  return element('div', { className: 'row' }, field(t('date'), date));
}

function removeButton(draft) {
  return element('button', {
    type: 'button', className: 'remove plain', textContent: t('remove'),
    onclick: () => { drafts = drafts.filter(other => other !== draft); drawDrafts(); }
  });
}

/** What this customer still owes, matching the name without caring about capitals or spaces. */
function owedBy(name) {
  const key = name?.trim().replace(/\s+/g, ' ').toLowerCase();
  return key ? owed.find(entry => entry.customer.trim().replace(/\s+/g, ' ').toLowerCase() === key)?.amount ?? 0 : 0;
}

function drawOwed() {
  const total = owed.reduce((sum, entry) => sum + entry.amount, 0);
  $('owedCard').hidden = !owed.length;
  $('owedTitle').textContent = `${t('toCollect')} · ${rupees(total)}`;
  $('owedList').replaceChildren(...owed.map(entry => element('li', {},
    element('div', {}, element('strong', { textContent: entry.customer }),
      element('small', { textContent: `${t('owes')} ${rupees(entry.amount)}` })),
    element('button', { type: 'button', textContent: t('gotPaid'), onclick: () => {
      notice();
      originalText = '';
      drafts = [{ type: 'PAYMENT', customer: entry.customer, amount: entry.amount, problems: [] }];
      drawDrafts();
      $('check').scrollIntoView({ block: 'nearest' });
    } }))));
}

/** A day as yyyy-mm-dd in her own time zone, offset from today. */
function isoDay(offset) {
  const day = new Date();
  day.setDate(day.getDate() + offset);
  return `${day.getFullYear()}-${String(day.getMonth() + 1).padStart(2, '0')}-${String(day.getDate()).padStart(2, '0')}`;
}

function isComplete(draft) {
  if (draft.type === 'PAYMENT') return !!draft.customer?.trim() && draft.amount > 0 && draft.amount <= owedBy(draft.customer);
  if (!draft.type || draft.quantity != null && !(draft.quantity > 0)) return false;
  if (draft.type !== 'MADE' && !(draft.amount != null && draft.amount >= 0)) return false;
  if (draft.type === 'SALE' && draft.owed != null && !(draft.owed >= 0 && draft.owed <= draft.amount)) return false;
  return draft.type === 'PURCHASE' ? !!draft.itemName?.trim() : !!draft.productId && draft.quantity > 0;
}

function editProduct(product) {
  editing = product;
  adding = false;
  const form = $('product');
  form.reset();
  if (product) for (const key of ['name', 'tamilName', 'price', 'cost', 'stock']) form.elements[key].value = product[key] ?? '';
  drawProductForm();
  if (product) form.elements.name.focus();
}

document.querySelectorAll('nav button').forEach(button => button.onclick = () => { notice(); show(button.dataset.view); });

function setTheme(theme) {
  document.documentElement.dataset.theme = theme;
  drawTheme();
}

$('collapse').onclick = () => {
  const menu = document.documentElement.dataset.menu === 'collapsed' ? 'open' : 'collapsed';
  localStorage.setItem('menu', menu);
  document.documentElement.dataset.menu = menu;
  drawMenu();
};
$('theme').onclick = () => {
  const theme = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
  localStorage.setItem('theme', theme);
  setTheme(theme);
};

// Follows the device until she chooses for herself.
matchMedia('(prefers-color-scheme: dark)').addEventListener('change', event => {
  if (!localStorage.getItem('theme')) setTheme(event.matches ? 'dark' : 'light');
});

$('language').onclick = () => {
  language = language === 'ta' ? 'en' : 'ta';
  localStorage.setItem('language', language);
  notice();
  translate();
};

$('message').onsubmit = event => {
  event.preventDefault();
  submit(event.target, async () => {
    originalText = $('text').value.trim();
    if (!originalText) return;
    drafts = await api('entries/understand', { text: originalText });
    // An amount that differs from price × quantity came from her, so corrections must not replace it.
    for (const draft of drafts) {
      const product = products.find(candidate => candidate.id === draft.productId);
      draft.amountTyped = draft.amount != null && !(product && draft.amount === product.price * draft.quantity);
    }
    drawDrafts();
  });
};

/** The microphone shows how long she has spoken, and becomes Stop while she does. */
function drawMic() {
  const mic = $('mic');
  mic.hidden = !voiceReady;
  mic.classList.toggle('recording', voiceState === 'recording');
  mic.setAttribute('aria-pressed', voiceState === 'recording');
  mic.disabled = voiceState === 'writing';
  $('message').querySelector('.primary').disabled = voiceState !== 'idle';
  const seconds = Math.floor((Date.now() - recordingStarted) / 1000);
  $('micLabel').textContent = voiceState === 'recording'
    ? `${t('stop')} ${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`
    : t(voiceState === 'writing' ? 'writing' : 'speak');
}

/** `keep` sends what she said. Logging out throws it away. */
function stopRecording(keep) {
  if (!recorder) return;
  recorder.keep = keep;
  recorder.stop();
}

$('mic').onclick = async () => {
  if (voiceState === 'recording') return stopRecording(true);
  // Phones only allow the microphone on https pages, or on this computer's own address.
  if (!window.isSecureContext || !navigator.mediaDevices?.getUserMedia || !window.MediaRecorder) {
    return notice('voiceNeedsSecure');
  }
  notice();
  let stream;
  try {
    stream = await navigator.mediaDevices.getUserMedia({ audio: true });
  } catch (error) {
    console.error(error);
    return notice(error.name === 'NotAllowedError' ? 'micBlocked' : 'micMissing');
  }
  const chunks = [];
  const loudest = listenForSpeech(stream);
  const thisRecorder = recorder = new MediaRecorder(stream);
  thisRecorder.ondataavailable = event => event.data.size && chunks.push(event.data);
  thisRecorder.onstop = () => {
    stream.getTracks().forEach(track => track.stop());
    clearInterval(recordingTimer);
    recorder = null;
    voiceState = 'idle';
    drawMic();
    const heard = loudest.stop() >= SPEECH_LEVEL;
    if (!thisRecorder.keep) return;
    if (!heard || !chunks.length) return notice('voiceSilent');
    // Chrome records WebM, Safari MP4: the server accepts both.
    sendVoice(new Blob(chunks, { type: thisRecorder.mimeType || chunks[0].type }));
  };
  thisRecorder.start();
  recordingStarted = Date.now();
  voiceState = 'recording';
  recordingTimer = setInterval(() => {
    if (Date.now() - recordingStarted >= MAX_SECONDS * 1000) stopRecording(true);
    else drawMic();
  }, 250);
  drawMic();
};

/** Keeps the loudest moment of the recording. `stop()` returns it, from 0 for silence to about 1. */
function listenForSpeech(stream) {
  const context = new AudioContext();
  const analyser = context.createAnalyser();
  context.createMediaStreamSource(stream).connect(analyser);
  const samples = new Float32Array(analyser.fftSize);
  let loudest = 0;
  const timer = setInterval(() => {
    analyser.getFloatTimeDomainData(samples);
    loudest = Math.max(loudest, Math.sqrt(samples.reduce((sum, sample) => sum + sample * sample, 0) / samples.length));
  }, 50);
  return { stop() { clearInterval(timer); context.close(); return loudest; } };
}

/** Adds the words to the box, so she can read and correct them before tapping Next. */
async function sendVoice(audio) {
  voiceState = 'writing';
  drawMic();
  const form = new FormData();
  form.append('audio', audio, 'voice');
  await submit($('message'), async () => {
    const { text } = await api('voice', form);
    const box = $('text');
    box.value = [box.value.trim(), text].filter(Boolean).join(' ').slice(0, 1000);
    box.focus();
  }, { 413: 'voiceUnclear', 415: 'voiceUnclear', 422: 'voiceUnclear', 503: 'voiceOff' });
  voiceState = 'idle';
  drawMic();
}

$('check').onsubmit = event => {
  event.preventDefault();
  if (!drafts.every(isComplete)) {
    drawDrafts();
    const badPayment = drafts.some(draft => draft.type === 'PAYMENT' && draft.customer?.trim() && draft.amount > 0
      && !isComplete(draft));
    notice(badPayment ? 'checkPayment' : 'fillIn');
    return;
  }
  submit(event.target, async () => {
    const lines = drafts.map(({ type, productId, itemName, quantity, unit, amount, customer, owed, entryDate }) => ({
      type, unit,
      itemName: type === 'PAYMENT' ? null : itemName,
      quantity: type === 'PAYMENT' ? null : quantity,
      productId: type === 'PURCHASE' || type === 'PAYMENT' ? null : productId,
      amount: type === 'MADE' ? null : amount,
      customer: type === 'SALE' || type === 'PAYMENT' ? customer?.trim() || null : null,
      owed: type === 'SALE' && owed > 0 ? owed : null,
      entryDate: entryDate || null
    }));
    await api('entries', { originalText, lines });
    drafts = [];
    $('text').value = '';
    drawDrafts();
    await refresh();
    notice('saved');
  });
};

$('notice').onclick = () => notice();
$('goSignUp').onclick = () => goToAccess(true);
$('goLogIn').onclick = () => goToAccess(false);

$('switchAccess').onclick = () => {
  signingUp = !signingUp;
  $('access').elements.pin.value = '';
  notice();
  drawAccess();
};

$('access').onsubmit = event => {
  event.preventDefault();
  const form = event.target;
  const details = Object.fromEntries(new FormData(form));
  if (!/^(\+?91|0)?[6-9][0-9]{9}$/.test(details.mobile.replace(/[\s()-]/g, ''))) return notice('badMobile');
  if (!isPin(details.pin)) return notice('badPin');
  submit(form, async () => {
    const owner = await api(signingUp ? 'account/signup' : 'account/login', details);
    form.reset();
    await signedIn(owner);
  }, { 400: 'weakPin', 401: 'wrongLogin', 409: 'mobileTaken', 429: 'locked' });
};

$('details').onsubmit = event => {
  event.preventDefault();
  submit(event.target, async () => {
    account = await api('account', Object.fromEntries(new FormData(event.target)), 'PUT');
    fillProfile();
    notice('saved');
  });
};

$('pin').onsubmit = event => {
  event.preventDefault();
  const form = event.target;
  const pins = Object.fromEntries(new FormData(form));
  if (!isPin(pins.currentPin) || !isPin(pins.newPin)) return notice('badPin');
  submit(form, async () => {
    await api('account/pin', pins, 'PUT');
    form.reset();
    notice('saved');
  }, { 400: 'weakPin', 422: 'wrongPin', 429: 'locked' });
};

$('logout').onclick = () => submit($('profile'), async () => {
  await api('account/logout', null, 'POST');
  signedOut();
});

$('cancel').onclick = () => { drafts = []; notice(); drawDrafts(); };
$('newProduct').onclick = () => {
  notice();
  adding = true;
  drawProductForm();
  $('product').elements.name.focus();
};
$('cancelProduct').onclick = () => editProduct(null);

$('product').onsubmit = event => {
  event.preventDefault();
  submit(event.target, async () => {
    const product = Object.fromEntries(new FormData(event.target));
    for (const key of ['price', 'cost', 'stock']) product[key] = Number(product[key]);
    await (editing ? api('products/' + editing.id, product, 'PUT') : api('products', product));
    editProduct(null);
    await refresh();
    notice('saved');
  }, { 409: 'duplicate' });
};

translate();
api('account').then(signedIn).catch(error => {
  signedOut();
  if (error.status !== 401) {
    console.error(error);
    notice('failed');
  }
});
