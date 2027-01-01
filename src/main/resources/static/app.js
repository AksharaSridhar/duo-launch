const words = {
  en: {
    other: 'தமிழ்', records: 'Records', products: 'Products', thisWeek: 'This week', schemes: 'Schemes', bankLoan: 'Bank loan', salesEachDay: 'Sales each day',
    asTable: 'Show as a table', readIt: 'Read it', bestSellers: 'Best sellers', weekSales: 'Sales', weekSpent: 'Spent',
    weekProfit: 'Profit on what you sold', weekCollected: 'Collected', weekToCollect: 'Still to collect',
    weekEmpty: 'Nothing recorded in the last 7 days yet.', noSales: 'No sales this week yet.', dayCol: 'Day',
    sameAsBefore: 'Same as the week before', moreThanBefore: 'more than the week before',
    lessThanBefore: 'less than the week before', profitHelp: 'Sales less what those things cost to make',
    owedFrom: 'from earlier sales', sold: 'sold', leftOver: 'Left after spending', loss: 'Spent more than sold',
    leftOverHelp: 'Sales less everything spent', result: 'Left', dailyResult: 'Each day: sales less spending', salesToday: 'Sales today', spentToday: 'Spent today',
    whatHappened: 'What did you sell, make or buy today?',
    bill: 'Bill', viewBill: 'View bill', billNumber: 'Bill no.', billDate: 'Date', billTo: 'To', itemCol: 'Item', quantityCol: 'Qty', priceCol: 'Price',
    amountCol: 'Amount', billPaid: 'Paid', billDue: 'Still to pay', billAllPaid: 'Paid in full', billThanks: 'Thank you!',
    billSaved: 'Saved as a picture in your downloads.', receipt: 'Receipt', viewReceipt: 'View receipt',
    receiptNumber: 'Receipt no.', receiptFrom: 'From', paidForCol: 'Paid for', soldOnCol: 'Sold on', received: 'Received',
    receiptDue: 'Left to pay after this', receiptNote: 'A receipt for money received. Made with Duo Launch.',
    billNote: 'This is a simple bill, not a GST tax invoice. Made with Duo Launch.',
    schemesButton: 'Government schemes for you',
    schemesPrivate: 'Your answers are only used to find schemes. They are not saved.', schemesFind: 'Find schemes',
    askAge: 'Your age', age18: '18 to 35', age36: '36 to 55', age56: '56 or above', askHome: 'Do you live in Tamil Nadu, with a family ration card?',
    askRunning: 'Is this business already running?', askWork: 'What work do you do?',
    askYears: 'Have you done this work for 5 years or more?', askSubsidy: 'Have you had a government subsidy for a business before?',
    askNeed: 'How much money do you need?', choose: 'Choose', yes: 'Yes', no: 'No',
    workCrochet: 'Crochet or knitting', workFood: 'Food, snacks or pickles', workOther: 'Something else',
    UPTO_50K: 'Up to ₹50,000', UPTO_3L: '₹50,000 to ₹3 lakh', UPTO_10L: '₹3 lakh to ₹10 lakh', OVER_10L: 'More than ₹10 lakh',
    LIKELY: '✓ Worth applying', ASK: '? Ask before applying', NO: '✕ Not a match now', takePapers: 'Papers to take',
    officialPage: 'Official page', schemesChecked: 'Checked against official pages on 26 December 2026. Rules change, and the bank or District Industries Centre decides. Applying does not mean you will get it.',
    TWEES: 'Tamil Nadu Women Entrepreneurs Empowerment Scheme (TWEES)',
    TWEESgives: 'For a new business costing up to ₹10 lakh. The government pays 25%, up to ₹2 lakh. You put in 5%, and a bank lends the rest. No security is needed. One person per family.',
    TWEESpapers: 'Aadhaar, ration card, community certificate, project report, price quotation with the seller’s GST number, passport photo, bank passbook',
    kindCraft: 'Craft work', kindNew: 'New business', kindAny: 'Any small business',
    KKT: 'Kalaignar Kaivinai Thittam (KKT)',
    KKTgives: 'A loan for craft and skilled workers. The government pays 25% of the loan, up to ₹50,000.',
    KKTpapers: 'Aadhaar, project report, welfare board card if you are a member',
    MUDRA: 'Pradhan Mantri Mudra loan',
    MUDRAgives: 'A bank loan for a small business, new or running, with no security. You repay all of it; there is no subsidy. Up to ₹50,000 is called Shishu, up to ₹5 lakh Kishore, and up to ₹10 lakh Tarun.',
    MUDRApapers: 'Ask your bank for its list. Your business summary in this app will help.',
    PMFME: 'PM food processing scheme (PMFME)',
    PMFMEgives: 'It paid 35% of the cost of a small food business, up to ₹10 lakh.',
    onlyNew: 'It is only for a new business, and yours is already running.',
    age18to55: 'It is for ages 18 to 55.', tamilNaduOnly: 'It is for people living in Tamil Nadu.',
    noOtherSubsidy: 'It is not given to anyone who has had another government subsidy.',
    projectOver10L: 'The whole project can cost ₹10 lakh at most.',
    tradeNotListed: 'Your work is not one of its 25 trades.', ageOver35: 'You must be above 35.',
    fiveYearsNeeded: 'You need 5 years of experience in the trade.',
    crochetAsk: 'Crochet is not named in its 25 trades. Ask if it counts under “Weaving & Embroidery”.',
    subsidyRepaid: 'If you had more than ₹1.5 lakh in Tamil Nadu subsidy in the last 5 years, that loan must be repaid first.',
    kktOver3L: 'News reports say its loans stop at ₹3 lakh. Ask about the limit.',
    mudraOver10L: 'Above ₹10 lakh, and up to ₹20 lakh, is only for people who have repaid a Tarun loan.',
    pmfmeEnded: 'News reports say it was approved until 30 September 2026. We could not confirm this, or an extension, on its official page. Ask if it is taking applications.',
    entryNote: 'If I can’t work out a sentence, it goes to an outside AI service with your product names, to understand it.',
    readByAi: 'AI helped to read this. Please check every line before you save.',
    applyTitle: 'Mudra loan application', applyOffer: 'Get your answers ready for a Shishu loan, up to ₹50,000. Your name, mobile and yearly sales are filled in for you.',
    applyStart: 'Prepare my application', applyIntro: 'These are the questions banks ask on the Shishu form. Leave out anything you don’t know yet; you can write it on the paper.',
    applyPrivate: 'Nothing here is saved, and what you type is not sent anywhere. If you speak, the recording goes to an outside service to be written down. Everything goes when you log out or close the app. Don’t type or speak your Aadhaar, PAN or account numbers; write them by hand, on the bank’s form only.',
    applySee: 'See my application', applyChange: 'Change something', applyDraft: '', applyNext: 'What to do next',
    applySteps: ['Print this page or save it as a PDF.', 'Ask your bank for its Shishu form and copy these answers onto it. Each bank’s form is a little different.',
      'Read the declaration on the bank’s form before you sign. It says that everything is true, that you have listed all your loans, that nothing is overdue, and that the bank may check your business and share what you told it.',
      'Take the papers listed at the end, and your business summary.'],
    applyLoan: 'The loan', applyYou: 'About you', applyWork: 'Your business', applyBank: 'Your bank',
    f_amount: 'How much do you need? (up to ₹50,000)', f_kind: 'What kind of loan?', f_purpose: 'What will you use it for?', f_father: 'Father’s or husband’s name',
    f_born: 'Date of birth', f_sex: 'Sex', f_study: 'Education', f_home: 'Home address', f_homeIs: 'Your home is', f_place: 'Business address, if it is not your home',
    f_placeIs: 'That place is', f_email: 'Email, if you have one', f_owned: 'Who owns the business?', f_activity: 'What do you make or sell?', f_since: 'Since when?',
    f_years: 'Years of experience', f_sales: 'Sales in a year', f_next: 'Sales you hope for next year', f_bank: 'Bank and branch where you have an account', f_loans: 'Loans you have now, and how much',
    p_purpose: 'A sewing machine, yarn and cloth', p_activity: 'Crochet bags and key chains', p_since: '2024', p_loans: 'None',
    yearNote: '12 average months from your records. Change it if it is not right.', yearNone: 'You need one full month of records before I can work this out.',
    o_term: 'Term loan: once, for a machine or tools', o_cash: 'Cash credit: take and return money for stock', o_female: 'Female', o_male: 'Male', o_other: 'Other',
    o_none: 'Did not study', o_ten: 'Up to 10th', o_twelve: '12th', o_graduate: 'Graduate', o_professional: 'Professional', o_owned: 'My own or my family’s', o_rented: 'Rented',
    o_proprietor: 'I do', o_joint: 'Two of us together', o_partners: 'A partnership',
    loanButton: 'Bank loan summary',
    loanTitle: 'Business summary', loanMonths: 'Months', back: '← Back', owner: 'Owner', business: 'Business',
    mobileLabel: 'Mobile', period: 'Period', recordsSince: 'Records since',
    avgSales: 'Sales in an average month', avgLeft: 'Left after spending, average month',
    stockValue: 'Stock in hand, at what it cost', stockNote: '{n} things ready to sell', byMonth: 'Month by month',
    monthCol: 'Month', salesCol: 'Sales', spentCol: 'Spent', leftCol: 'Left', profitCol: 'Profit on sold',
    soFar: 'so far', total: 'Total', average: 'Average month',
    averageNote: 'The average uses {n} full months with records.', averageOne: 'The average uses 1 full month with records.',
    averageNow: 'Only this month has records so far, so the average is this month alone.',
    loanHonest: 'Made in Duo Launch from what the owner recorded. Not checked by an accountant.',
    loanEmpty: 'Nothing recorded in these months yet.', bring: 'A bank usually also asks for',
    bringId: 'Aadhaar and PAN card', bringBank: 'Your bank statement for the last 6 months',
    bringUdyam: 'Udyam registration (free at udyamregistration.gov.in)',
    bringPhotos: 'Photos of what you make, and a few bills or orders', print: 'Print or save PDF',
    copiedSummary: 'Copied. Paste it into WhatsApp or an email.',
    example: 'Sold 2 crochet bags for ₹900, bought 3 balls of yarn for ₹300',
    next: 'Next', isThisRight: 'Did I get this right?', cancel: 'Cancel', save: 'Save', recent: 'Recent records',
    SALE: 'Sold', PURCHASE: 'Bought', MADE: 'Made', RETURN: 'Returned', chooseType: 'Sold, bought, made or returned?',
    whoReturned: 'Who returned it? (optional)', worth: 'Worth (₹)', backInStock: 'Not damaged, put back in stock',
    offOwed: 'off what they owe', givenBack: 'to give back in money', wasOff: 'taken off what they owed', wasGivenBack: 'given back', notRestocked: 'Not put back in stock', billReturned: 'Returned', product: 'Product',
    chooseProduct: 'Which product?', item: 'What did you buy?', quantity: 'How many?', amount: 'Amount (₹)',
    customer: 'Who bought? (optional)', owed: 'Still to pay (₹)', owes: 'owes', PAYMENT: 'Got paid',
    whoPaid: 'Who paid you?', kind: 'What happened', remind: 'Remind', remindTitle: 'Remind {name}',
    messageIn: 'Message in', message: 'Message', copy: 'Copy', share: 'Share', sendWhatsApp: 'WhatsApp',
    copied: 'Copied. Paste it into WhatsApp or a text message.',
    remindNote: 'Nothing is sent until you choose who to send it to. You can change the words first.', chooseCustomer: 'Choose who', toCollect: 'Money to collect', gotPaid: 'Got paid', paidBack: 'Paid back',
    checkPayment: 'A payment must come from someone who owes you, and be no more than they owe.',
    remove: 'Remove this line', addProduct: 'Add product', editProduct: 'Change this product',
    name: 'Product name', tamilName: 'Name in Tamil (optional)', price: 'Selling price (₹)',
    cost: 'Cost to make (₹)', stock: 'In stock', edit: 'Change', saved: 'Saved',
    filter: 'Filter', filterAll: 'All', filterWhen: 'When', filterCustomer: 'Customer', filterFrom: 'From', filterTo: 'To', filterClear: 'Clear filters',
    filterTimes: { '': 'Any time', today: 'Today', week: 'Last 7 days', month: 'This month', lastMonth: 'Last month', dates: 'Choose dates' },
    filterAnyProduct: 'All products', filterAnyone: 'Everyone', noMatches: 'No records match these filters.',
    showMore: count => `Show ${count} more`, showOlder: 'Show older records', showLess: 'Show less',
    changeRecord: 'Change this record', deleteRecord: 'Delete', keepRecord: 'Keep it', deleted: 'Deleted',
    deleteNote: 'Delete this record? Your totals, stock and money owed will change as if it was never written.',
    paidAlready: 'This customer has already paid towards this sale, or returned something from it. Change or delete that record first.',
    checkPaid: 'That is more than this customer owed.',
    forgotPin: 'Forgot PIN?', newPinTitle: 'Choose a new PIN', rememberPin: 'I remember my PIN', codeLabel: 'Recovery code (12 numbers)',
    codeHelp: 'The code you wrote down when you made your account or took a new one in Profile.',
    badCode: 'The recovery code is 12 numbers.', wrongCode: 'The mobile number or recovery code is wrong.',
    lockedCode: 'Too many wrong codes. Try again in 15 minutes.',
    recoveryCode: 'Recovery code', recoveryHas: 'You have a code. If you lost it, get a new one and the old one stops working.',
    recoveryNone: 'You have no code yet. Without one, a forgotten PIN cannot be changed.', getCode: 'Get a code', getNewCode: 'Get a new code',
    newCodeNote: 'Write this down on paper and keep it safe. If you forget your PIN, this code lets you choose a new one.',
    newCodePrivate: 'It is shown only this once. Never tell it to anyone.', wroteItDown: 'I wrote it down', copiedCode: 'Copied', noEntries: 'No records yet', noProducts: 'Add the things you sell, with the price and cost of each one.',
    installTitle: 'Put Duo Launch on your home screen', installWhy: 'It gets its own icon and opens on the whole screen, like your other apps.', installNow: 'Add to home screen',
    installIphone: ['Tap the Share button in Safari. If you don’t see it, tap ••• first.', 'Choose “Add to Home Screen”.', 'Tap “Add”.'],
    installAndroid: ['Open the browser menu, ⋮.', 'Choose “Add to Home screen” or “Install app”.', 'Tap “Add” or “Install”.'],
    tipCount: 'Tip {n} of 3', tipSkip: 'Skip tips', tipNext: 'Next', tipDone: 'Done', tipsAgain: 'Show the first tips again',
    tipTitles: ['Add a product', 'Speak a sale', 'Ask a question'], tipWrite: 'Write a sale',
    tipProduct: 'Give its name, the price and what it costs you to make. Then the app can work out your profit.',
    tipSpeak: example => `Tap the big microphone and say “${example}”. You check it before anything is saved.`,
    tipType: example => `Write “${example}” in the box, then tap Next. You check it before anything is saved.`,
    tipSale: (name, price) => `Sold 1 ${name} for ${price} rupees`, tipSaleAny: 'Sold 2 bags for 900 rupees',
    tipAsk: 'Tap the woman with the headset and ask “How much profit did I make this week?”',
    addPhoto: 'Add a photo', changePhoto: 'Change photo', removePhoto: 'Remove photo',
    photoUnreadable: 'That picture can’t be opened. Please choose another.', photoFailed: 'The product is saved, but not its photo. Tap Save to try again.',
    priceAdvice: 'Price advice',
    adviceNoCost: 'Add what it costs you to make, to get pricing advice.',
    adviceLoss: (loss, aim, profit) => `You lose ${loss} on each one. A price of ${aim} would earn you ${profit} on each.`,
    adviceNothing: (aim, profit) => `You earn nothing on this. A price of ${aim} would earn you ${profit} on each.`,
    adviceThin: (keeps, aim, profit) => `You keep only ${keeps} of every ₹100. A price of ${aim} would earn you ${profit} on each.`,
    adviceSoldLow: (soldFor, aim) => `Lately you sold it for about ${soldFor} each, below your price. Try not to go below ${aim}.`,
    adviceGood: aim => `Good price. If someone bargains, try not to go below ${aim}.`, adviceGoodOnly: 'Good price.',
    usePrice: price => `Change price to ${price}`,
    priceNote: 'This advice aims for you to keep at least ₹30 of every ₹100. It is a rule of thumb, so also check what others charge. Count materials, packing, current and your own time in the cost.',
    profitEach: 'Profit on each', checkStock: 'Please count your stock',
    notifications: 'Notifications', noNotifications: 'Nothing new', markRead: 'Mark as read', clear: 'Clear',
    runningLow: 'Running low', left: '{n} left', noneLeft: 'None left',
    lowAt: 'Remind me when this many are left', lowAtNote: 'Leave it empty for no reminder.',
    fillIn: 'Please fill in the highlighted boxes.', whoOwes: 'Say who still has to pay, so it shows in Money to collect.', whichDay: 'Which day was it?', usualPrice: 'Usual price', off: 'off', offEach: 'off each', duplicate: 'You already have a product with this name.',
    failed: 'That did not work. Please try again.', kg: 'kg', g: 'g', litre: 'litre', packet: 'packets', piece: 'pieces',
    metre: 'metres', ball: 'balls', pair: 'pairs', box: 'boxes', bottle: 'bottles', set: 'sets', date: 'Day',
    profile: 'Profile', logIn: 'Log in', signUp: 'Create account', tabSignUp: 'Create account',
    yourName: 'Your name', businessName: 'Business name',
    mobile: 'Mobile number', otherMobile: 'Use another number', pinLogIn: '6-digit PIN', pinSignUp: 'Choose a 6-digit PIN',
    private: 'Other owners cannot see your records. Never tell anyone your PIN.', yourDetails: 'Your details',
    changePin: 'Change PIN', currentPin: 'Current PIN', newPin: 'New 6-digit PIN', logout: 'Log out',
    leaveTitle: 'Log out?', leaveNote: 'Anything you have not saved will be lost.',
    badMobile: 'Enter a 10-digit mobile number.', badPin: 'The PIN must be 6 numbers.',
    weakPin: 'That PIN is easy to guess. Choose another.', wrongLogin: 'The mobile number or PIN is wrong.',
    wrongPin: 'The current PIN is wrong.', locked: 'Too many wrong PINs. Try again in 15 minutes.',
    mobileTaken: 'This number already has an account. Please log in.', logInAgain: 'Please log in again.',
    collapse: 'Collapse menu', expand: 'Open menu',
    speak: 'Speak', orType: 'Or type it', stop: 'Stop', writing: 'Writing it down…',
    micBlocked: 'To speak, allow the microphone for this site. You can also type.',
    micMissing: 'No microphone was found. Please type instead.',
    voiceNeedsSecure: 'Voice needs a secure (https) link on this phone. Please type for now.',
    ask: 'Ask', askClose: 'Close', askTitle: 'Ask about your business', askLabel: 'Your question', askSend: 'Ask', askExample: 'How much profit did I make this week?',
    askHello: 'Hello! Ask me anything about your business, in Tamil or English. I answer from your own records.',
    askNote: 'I only answer, and change nothing. A question I don’t know goes to an outside AI service, with your product names, to understand it. Your records are not sent.',
    askIdeas: ['How much profit did I make this week?', 'Who still owes me money?', 'What sells the most?', 'What should I make next?',
      'Are my prices okay?', 'What is running low?'],
    askLooking: 'Looking at your records…', askFailed: 'I could not answer just now. Please ask again.', askAi: 'AI worked out what you meant. The answer is from your records.',
    readAloud: 'Listen', goPage: { week: 'Open This week', products: 'Open Products', records: 'Open Records', schemes: 'Find schemes', loan: 'Open the summary', offer: 'Write a message' },
    offerTitle: 'Message for customers', offerProduct: 'What is it about?', offerGreeting: 'Only a greeting', offerOccasion: 'Occasion', offerNoOccasion: 'No occasion',
    offerPrice: 'Offer price (₹, optional)', offerWrite: 'Write it', offerAgain: 'Write another', offerWriting: 'Writing…',
    offerAi: 'Written by AI. Read it and change anything you like before you send it.', offerPlain: 'AI could not write one just now, so this is a simple message. Change anything you like.',
    offerChoose: 'Choose a product or an occasion.', offerTooHigh: 'The offer price must be lower than the usual price.',
    offerLoss: loss => `At this price you lose ${loss} on each one.`, offerNothing: 'At this price you earn nothing.',
    offerThin: keeps => `At this price you keep only ${keeps} of every ₹100.`,
    occasions: { PONGAL: 'Pongal', TAMIL_NEW_YEAR: 'Tamil New Year', NEW_YEAR: 'New Year', RAMZAN: 'Ramzan (Eid)', NAVARATRI: 'Navaratri', DEEPAVALI: 'Deepavali', CHRISTMAS: 'Christmas' },
    listen: 'Listen to your week', gettingVoice: 'Getting ready…',
    listenFailed: 'It could not be read aloud right now. You can read it here.',
    voiceOff: 'Voice is not available right now. Please type.',
    voiceUnclear: 'That was not clear enough to write down. Please try again.',
    voiceSilent: 'Nothing was heard. Tap Speak and talk close to the phone.',
    toDark: 'Switch to dark mode', toLight: 'Switch to light mode',
    seeMore: 'See what it does',
    gainsTitle: 'What it does for you',
    gain1Title: 'Know your real profit', gain1: 'See what you earn on each product, and get advice when a price is too low.',
    gain2Title: 'Never run out', gain2: 'Get a reminder when a product is running low.',
    gain3Title: 'Collect what you are owed', gain3: 'See who has to pay you, and get a polite reminder ready for WhatsApp.',
    gain4Title: 'Bills and offers', gain4: 'Make bills and receipts, and festival messages for your customers.',
    gain5Title: 'Ask, and hear the answer', gain5: '“How much did I earn this week?” Ask by speaking or typing.',
    gain6Title: 'Schemes and bank loans', gain6: 'Find government schemes that may suit you, and make a business summary for the bank.',
    kindsTitle: 'For whatever you make and sell',
    kind1: 'Snacks and sweets', kind2: 'Pickles and masalas', kind3: 'Tailoring', kind4: 'Crochet and crafts', kind5: 'Flowers', kind6: 'Jewellery', kind7: 'Small shops',
    trustTitle: 'You are always in charge',
    trust1: 'Nothing is saved until you say it is right.', trust2: 'Other owners cannot see your records.', trust3: 'Change between Tamil and English whenever you like.',
    closing: 'Start with today’s first sale',
    headline: 'Tell it what you sold. See what you earned.',
    lead: 'Speak or write about your day in Tamil or English, and Duo Launch keeps the accounts for your small business. Snacks, crochet, tailoring: whatever you make and sell.',
    howTitle: 'One sentence becomes your accounts',
    step1Title: 'Speak or write about your day', step1: 'Just like “Sold 2 crochet bags for ₹900”.',
    step2Title: 'Check what it understood', step2: 'Nothing is saved until you say it is right.',
    step3Title: 'See how you are doing', step3: 'Sales, spending, stock, and the profit on each thing you sell.',
    exampleSold: 'Crochet bag', exampleSoldDetail: 'Sold · 2', exampleBought: 'Yarn', exampleBoughtDetail: 'Bought · 3 balls'
  },
  ta: {
    other: 'English', records: 'பதிவுகள்', products: 'பொருட்கள்', thisWeek: 'இந்த வாரம்', schemes: 'திட்டங்கள்', bankLoan: 'வங்கி',
    salesEachDay: 'ஒவ்வொரு நாளும் விற்பனை', asTable: 'அட்டவணையாகக் காட்டு', readIt: 'படிக்க', bestSellers: 'அதிகம் விற்றவை',
    weekSales: 'விற்பனை', weekSpent: 'செலவு', weekProfit: 'விற்றதில் லாபம்', weekCollected: 'வசூலானது',
    weekToCollect: 'இன்னும் வர வேண்டியது', weekEmpty: 'கடந்த 7 நாட்களில் எதுவும் பதிவு செய்யவில்லை.',
    noSales: 'இந்த வாரம் இன்னும் விற்பனை இல்லை.', dayCol: 'நாள்', sameAsBefore: 'முந்தைய வாரம் போலவே',
    moreThanBefore: 'முந்தைய வாரத்தை விட அதிகம்', lessThanBefore: 'முந்தைய வாரத்தை விட குறைவு',
    profitHelp: 'விற்ற விலையில் செய்த செலவைக் கழித்தது', owedFrom: 'முந்தைய விற்பனைகளிலிருந்து', sold: 'விற்றது',
    leftOver: 'செலவு போக மீதி', loss: 'விற்றதை விட செலவு அதிகம்', leftOverHelp: 'விற்பனையில் எல்லா செலவையும் கழித்தது',
    result: 'மீதி', dailyResult: 'ஒவ்வொரு நாளும்: விற்பனை கழித்து செலவு', salesToday: 'இன்றைய விற்பனை', spentToday: 'இன்றைய செலவு',
    whatHappened: 'இன்று என்ன விற்றீர்கள், செய்தீர்கள், வாங்கினீர்கள்?',
    bill: 'ரசீது', viewBill: 'ரசீதைப் பார்', billNumber: 'ரசீது எண்', billDate: 'தேதி', billTo: 'வாங்கியவர்', itemCol: 'பொருள்', quantityCol: 'அளவு', priceCol: 'விலை',
    amountCol: 'தொகை', billPaid: 'கொடுத்தது', billDue: 'தர வேண்டியது', billAllPaid: 'முழுவதும் கொடுத்தாச்சு', billThanks: 'நன்றி!',
    billSaved: 'படமாக downloads-இல் சேமிக்கப்பட்டது.', receipt: 'பணம் பெற்ற ரசீது', viewReceipt: 'ரசீதைப் பார்',
    receiptNumber: 'ரசீது எண்', receiptFrom: 'கொடுத்தவர்', paidForCol: 'எதற்காக', soldOnCol: 'விற்ற நாள்', received: 'பெற்ற தொகை',
    receiptDue: 'இதன் பிறகு தர வேண்டியது', receiptNote: 'பணம் பெற்றதற்கான ரசீது. Duo Launch-இல் தயாரித்தது.',
    billNote: 'இது எளிய ரசீது; GST வரி விலைப்பட்டியல் அல்ல. Duo Launch-இல் தயாரித்தது.',
    schemesButton: 'உங்களுக்கான அரசுத் திட்டங்கள்',
    schemesPrivate: 'திட்டங்களைக் கண்டுபிடிக்க மட்டுமே உங்கள் பதில்கள் பயன்படும். அவை சேமிக்கப்படாது.', schemesFind: 'திட்டங்களைக் காட்டு',
    askAge: 'உங்கள் வயது', age18: '18 முதல் 35 வரை', age36: '36 முதல் 55 வரை', age56: '56 அல்லது அதற்கு மேல்', askHome: 'குடும்ப அட்டையுடன் தமிழ்நாட்டில் வசிக்கிறீர்களா?',
    askRunning: 'இந்தத் தொழில் ஏற்கனவே நடக்கிறதா?', askWork: 'என்ன தொழில் செய்கிறீர்கள்?',
    askYears: 'இந்தத் தொழிலில் 5 ஆண்டு அல்லது அதற்கு மேல் அனுபவம் உள்ளதா?', askSubsidy: 'தொழிலுக்காக இதற்கு முன் அரசு மானியம் பெற்றிருக்கிறீர்களா?',
    askNeed: 'எவ்வளவு பணம் தேவை?', choose: 'தேர்ந்தெடுங்கள்', yes: 'ஆம்', no: 'இல்லை',
    workCrochet: 'குரோஷே அல்லது பின்னல்', workFood: 'உணவு, தின்பண்டம், ஊறுகாய்', workOther: 'வேறு தொழில்',
    UPTO_50K: '₹50,000 வரை', UPTO_3L: '₹50,000 முதல் ₹3 லட்சம் வரை', UPTO_10L: '₹3 லட்சம் முதல் ₹10 லட்சம் வரை', OVER_10L: '₹10 லட்சத்துக்கு மேல்',
    LIKELY: '✓ விண்ணப்பிக்கலாம்', ASK: '? முதலில் கேளுங்கள்', NO: '✕ இப்போது பொருந்தாது', takePapers: 'கொண்டு செல்ல வேண்டியவை',
    officialPage: 'அதிகாரப்பூர்வ பக்கம்', schemesChecked: '26 டிசம்பர் 2026 அன்று அதிகாரப்பூர்வ பக்கங்களில் சரிபார்த்தது. விதிகள் மாறலாம்; வங்கி அல்லது மாவட்டத் தொழில் மையம்தான் முடிவு செய்யும். விண்ணப்பித்தால் கண்டிப்பாகக் கிடைக்கும் என்று பொருள் இல்லை.',
    TWEES: 'தமிழ்நாடு மகளிர் தொழில்முனைவோர் திட்டம் (TWEES)',
    TWEESgives: '₹10 லட்சம் வரை செலவாகும் புதிய தொழிலுக்கு. அரசு 25% தரும், அதிகபட்சம் ₹2 லட்சம். நீங்கள் 5% போட வேண்டும்; மீதி வங்கிக் கடன். பிணை தேவையில்லை. ஒரு குடும்பத்தில் ஒருவருக்கு மட்டும்.',
    TWEESpapers: 'ஆதார், ரேஷன் அட்டை, சாதிச் சான்றிதழ், திட்ட அறிக்கை, விற்பனையாளர் GST எண்ணுடன் விலைப்புள்ளி, புகைப்படம், வங்கிக் கணக்குப் புத்தகம்',
    kindCraft: 'கைவினை', kindNew: 'புதிய தொழில்', kindAny: 'எந்தச் சிறுதொழிலும்',
    KKT: 'கலைஞர் கைவினைத் திட்டம் (KKT)',
    KKTgives: 'கைவினைஞர்களுக்கான கடன். கடனில் 25% அரசு தரும், அதிகபட்சம் ₹50,000.',
    KKTpapers: 'ஆதார், திட்ட அறிக்கை, நலவாரிய உறுப்பினராக இருந்தால் அதன் அட்டை',
    MUDRA: 'பிரதம மந்திரி முத்ரா கடன்',
    MUDRAgives: 'புதிய அல்லது நடந்துகொண்டிருக்கும் சிறுதொழிலுக்குப் பிணை இல்லாத வங்கிக் கடன். முழுவதையும் திருப்பிச் செலுத்த வேண்டும்; மானியம் இல்லை. ₹50,000 வரை சிசு, ₹5 லட்சம் வரை கிஷோர், ₹10 லட்சம் வரை தருண்.',
    MUDRApapers: 'உங்கள் வங்கியிடம் பட்டியல் கேளுங்கள். இந்தச் செயலியில் உள்ள தொழில் சுருக்கம் உதவும்.',
    PMFME: 'பிரதமரின் உணவு பதப்படுத்தும் திட்டம் (PMFME)',
    PMFMEgives: 'சிறு உணவுத் தொழிலின் செலவில் 35% தந்தது, அதிகபட்சம் ₹10 லட்சம்.',
    onlyNew: 'இது புதிய தொழிலுக்கு மட்டும்; உங்கள் தொழில் ஏற்கனவே நடக்கிறது.',
    age18to55: 'இது 18 முதல் 55 வயது வரை உள்ளவர்களுக்கு.', tamilNaduOnly: 'இது தமிழ்நாட்டில் வசிப்பவர்களுக்கு.',
    noOtherSubsidy: 'வேறு அரசு மானியம் பெற்றவர்களுக்கு இது கிடைக்காது.',
    projectOver10L: 'மொத்தத் திட்டச் செலவு ₹10 லட்சத்துக்குள் இருக்க வேண்டும்.',
    tradeNotListed: 'உங்கள் தொழில் இதன் 25 தொழில்களில் இல்லை.', ageOver35: '35 வயதுக்கு மேல் இருக்க வேண்டும்.',
    fiveYearsNeeded: 'அந்தத் தொழிலில் 5 ஆண்டு அனுபவம் வேண்டும்.',
    crochetAsk: 'குரோஷே இதன் 25 தொழில்களில் பெயராக இல்லை. “துணி நெய்தல், துணிகளில் கலைவேலைப்பாடு” என்பதில் வருமா என்று கேளுங்கள்.',
    subsidyRepaid: 'கடந்த 5 ஆண்டுகளில் ₹1.5 லட்சத்துக்கு மேல் தமிழ்நாடு அரசு மானியம் பெற்றிருந்தால், அந்தக் கடனை முதலில் அடைத்திருக்க வேண்டும்.',
    kktOver3L: 'கடன் ₹3 லட்சம் வரைதான் என்று செய்திகள் சொல்கின்றன. வரம்பைக் கேளுங்கள்.',
    mudraOver10L: '₹10 லட்சத்துக்கு மேல் ₹20 லட்சம் வரை, தருண் கடனை அடைத்தவர்களுக்கு மட்டும்.',
    pmfmeEnded: '30 செப்டம்பர் 2026 வரை அனுமதிக்கப்பட்டது என்று செய்திகள் சொல்கின்றன. இதையோ நீட்டிப்பையோ அதிகாரப்பூர்வ பக்கத்தில் உறுதிசெய்ய முடியவில்லை. இப்போது விண்ணப்பம் பெறுகிறார்களா என்று கேளுங்கள்.',
    entryNote: 'ஒரு வாக்கியம் எனக்குப் புரியவில்லை என்றால், அதைப் புரிந்துகொள்ள உங்கள் பொருட்களின் பெயர்களுடன் வெளியில் உள்ள AI சேவைக்குச் செல்லும்.',
    readByAi: 'இதைப் புரிந்துகொள்ள AI உதவியது. சேமிக்கும் முன் ஒவ்வொரு வரியையும் சரிபாருங்கள்.',
    applyTitle: 'முத்ரா கடன் விண்ணப்பம்', applyOffer: '₹50,000 வரையிலான சிசு கடனுக்கு உங்கள் பதில்களைத் தயார் செய்யுங்கள். உங்கள் பெயர், மொபைல், ஆண்டு விற்பனை ஏற்கனவே நிரப்பப்பட்டிருக்கும்.',
    applyStart: 'விண்ணப்பத்தைத் தயார் செய்', applyIntro: 'சிசு படிவத்தில் வங்கிகள் கேட்கும் கேள்விகள் இவை. இப்போது தெரியாததை விட்டுவிடுங்கள்; பிறகு தாளில் எழுதலாம்.',
    applyPrivate: 'இங்கே எதுவும் சேமிக்கப்படாது. நீங்கள் எழுதுவது எங்கும் அனுப்பப்படாது. பேசினால், அதை எழுத்தாக்க அந்தப் பதிவு வெளியில் உள்ள ஒரு சேவைக்குச் செல்லும். வெளியேறும்போது அல்லது செயலியை மூடும்போது எல்லாம் போய்விடும். ஆதார், PAN, வங்கிக் கணக்கு எண்களை இங்கே எழுதவோ சொல்லவோ வேண்டாம்; வங்கியின் படிவத்தில் மட்டும் கையால் எழுதுங்கள்.',
    applySee: 'என் விண்ணப்பத்தைப் பார்', applyChange: 'மாற்று', applyDraft: 'இது பார்த்து எழுதுவதற்கான வரைவு. வங்கியின் படிவம் அல்ல.', applyNext: 'அடுத்து என்ன செய்வது',
    applySteps: ['இந்தப் பக்கத்தை அச்சிடுங்கள் அல்லது PDF ஆகச் சேமியுங்கள்.', 'உங்கள் வங்கியில் சிசு படிவத்தைக் கேட்டு, இந்தப் பதில்களை அதில் எழுதுங்கள். ஒவ்வொரு வங்கியின் படிவமும் சற்று மாறுபடும்.',
      'வங்கியின் படிவத்தில் கையெழுத்திடும் முன் உறுதிமொழியைப் படியுங்கள். எல்லாம் உண்மை, உங்கள் எல்லாக் கடன்களையும் சொல்லியிருக்கிறீர்கள், எந்தத் தவணையும் பாக்கி இல்லை, வங்கி உங்கள் தொழிலைப் பார்வையிடலாம், நீங்கள் சொன்னதைப் பகிரலாம் என்று அதில் இருக்கும்.',
      'கடைசியில் உள்ள ஆவணங்களையும் உங்கள் தொழில் சுருக்கத்தையும் எடுத்துச் செல்லுங்கள்.'],
    applyLoan: 'கடன்', applyYou: 'உங்களைப் பற்றி', applyWork: 'உங்கள் தொழில்', applyBank: 'உங்கள் வங்கி',
    f_amount: 'எவ்வளவு தேவை? (₹50,000 வரை)', f_kind: 'எந்த வகைக் கடன்?', f_purpose: 'எதற்காகப் பயன்படுத்துவீர்கள்?', f_father: 'தந்தை அல்லது கணவர் பெயர்',
    f_born: 'பிறந்த தேதி', f_sex: 'பாலினம்', f_study: 'கல்வி', f_home: 'வீட்டு முகவரி', f_homeIs: 'உங்கள் வீடு', f_place: 'தொழில் முகவரி (வீட்டில் இல்லை என்றால்)',
    f_placeIs: 'தொழில் நடக்கும் இடம்', f_email: 'மின்னஞ்சல் (இருந்தால்)', f_owned: 'தொழிலின் உரிமையாளர் யார்?', f_activity: 'என்ன செய்கிறீர்கள் அல்லது விற்கிறீர்கள்?', f_since: 'எப்போதிலிருந்து?',
    f_years: 'எத்தனை ஆண்டு அனுபவம்?', f_sales: 'ஓர் ஆண்டு விற்பனை', f_next: 'அடுத்த ஆண்டு எதிர்பார்க்கும் விற்பனை', f_bank: 'உங்கள் கணக்கு உள்ள வங்கி, கிளை', f_loans: 'இப்போது உள்ள கடன்கள், எவ்வளவு',
    p_purpose: 'தையல் இயந்திரம், நூல், துணி', p_activity: 'குரோஷே பை, கீ செயின்', p_since: '2024', p_loans: 'இல்லை',
    yearNote: 'உங்கள் பதிவுகளின் மாத சராசரி × 12. சரியில்லை என்றால் மாற்றுங்கள்.', yearNone: 'இதைக் கணக்கிட ஒரு முழு மாதப் பதிவுகள் தேவை.',
    o_term: 'டெர்ம் லோன்: இயந்திரம், கருவி வாங்க ஒரே முறை', o_cash: 'கேஷ் கிரெடிட்: சரக்குக்கு எடுத்துத் திருப்பிக் கட்டுவது', o_female: 'பெண்', o_male: 'ஆண்', o_other: 'மற்றவர்',
    o_none: 'படிக்கவில்லை', o_ten: '10-ஆம் வகுப்பு வரை', o_twelve: '12-ஆம் வகுப்பு', o_graduate: 'பட்டதாரி', o_professional: 'தொழில்முறைக் கல்வி', o_owned: 'சொந்தம்', o_rented: 'வாடகை',
    o_proprietor: 'நான் மட்டும்', o_joint: 'இருவர் சேர்ந்து', o_partners: 'கூட்டாண்மை',
    loanButton: 'வங்கிச் சுருக்கம்',
    loanTitle: 'தொழில் சுருக்கம்', loanMonths: 'மாதங்கள்', back: '← பின்செல்', owner: 'உரிமையாளர்', business: 'தொழில்',
    mobileLabel: 'மொபைல்', period: 'காலம்', recordsSince: 'பதிவுகள் தொடங்கியது',
    avgSales: 'மாத சராசரி விற்பனை', avgLeft: 'செலவு போக மாத சராசரி மீதி',
    stockValue: 'கையிருப்பு (செய்த செலவில்)', stockNote: 'விற்கத் தயாராக {n} பொருட்கள்', byMonth: 'மாதா மாதம்',
    monthCol: 'மாதம்', salesCol: 'விற்பனை', spentCol: 'செலவு', leftCol: 'மீதி', profitCol: 'விற்றதில் லாபம்',
    soFar: 'இதுவரை', total: 'மொத்தம்', average: 'மாத சராசரி',
    averageNote: 'சராசரி, பதிவுள்ள {n} முழு மாதங்களிலிருந்து.', averageOne: 'சராசரி, பதிவுள்ள 1 முழு மாதத்திலிருந்து.',
    averageNow: 'இந்த மாதம் மட்டுமே பதிவுகள் உள்ளன, அதனால் சராசரி இந்த மாதம் மட்டும்.',
    loanHonest: 'உரிமையாளர் பதிவு செய்தவற்றிலிருந்து Duo Launch தயாரித்தது. கணக்காளர் சரிபார்க்கவில்லை.',
    loanEmpty: 'இந்த மாதங்களில் இன்னும் எதுவும் பதிவு இல்லை.', bring: 'வங்கி பொதுவாக இவற்றையும் கேட்கும்',
    bringId: 'ஆதார், PAN அட்டை', bringBank: 'கடந்த 6 மாத வங்கி அறிக்கை',
    bringUdyam: 'Udyam பதிவு (udyamregistration.gov.in-ல் இலவசம்)',
    bringPhotos: 'நீங்கள் செய்யும் பொருட்களின் படங்கள், சில ரசீதுகள் அல்லது ஆர்டர்கள்', print: 'அச்சிடு / PDF',
    copiedSummary: 'நகலெடுத்தாச்சு. WhatsApp-லோ email-லோ ஒட்டுங்கள்.',
    example: '2 குரோஷே பை 900 ரூபாய்க்கு விற்றேன், 3 பந்து நூல் 300 ரூபாய்க்கு வாங்கினேன்',
    next: 'அடுத்து', isThisRight: 'இது சரியா?', cancel: 'வேண்டாம்', save: 'சேமி', recent: 'சமீபத்திய பதிவுகள்',
    SALE: 'விற்றது', PURCHASE: 'வாங்கியது', MADE: 'செய்தது', RETURN: 'திரும்பி வந்தது', chooseType: 'விற்றதா, வாங்கியதா, செய்ததா, திரும்பி வந்ததா?',
    whoReturned: 'யார் திருப்பிக் கொடுத்தார்? (விருப்பம்)', worth: 'மதிப்பு (₹)', backInStock: 'சேதமில்லை, கையிருப்பில் சேர்',
    offOwed: 'தர வேண்டியதில் கழியும்', givenBack: 'பணமாகத் திருப்பித் தர வேண்டும்', wasOff: 'தர வேண்டியதில் கழிந்தது', wasGivenBack: 'பணமாகத் திருப்பித் தந்தது', notRestocked: 'கையிருப்பில் சேர்க்கவில்லை', billReturned: 'திரும்பி வந்தது', product: 'பொருள்',
    chooseProduct: 'எந்தப் பொருள்?', item: 'என்ன வாங்கினீர்கள்?', quantity: 'எத்தனை?', amount: 'தொகை (₹)',
    customer: 'யார் வாங்கினார்? (விருப்பம்)', owed: 'இன்னும் தர வேண்டியது (₹)', owes: 'தர வேண்டியது',
    PAYMENT: 'பணம் வந்தது', whoPaid: 'யார் கொடுத்தார்?', kind: 'என்ன நடந்தது', remind: 'நினைவூட்டு',
    remindTitle: '{name}-க்கு நினைவூட்டல்', messageIn: 'செய்தியின் மொழி', message: 'செய்தி', copy: 'நகலெடு',
    share: 'பகிர்', sendWhatsApp: 'WhatsApp', copied: 'நகலெடுத்தாச்சு. WhatsApp-லோ குறுஞ்செய்தியிலோ ஒட்டுங்கள்.',
    remindNote: 'யாருக்கு அனுப்புவது என்று நீங்கள் தேர்ந்தெடுக்கும் வரை எதுவும் போகாது. சொற்களை முதலில் மாற்றலாம்.', chooseCustomer: 'யார் என்று தேர்ந்தெடுக்கவும்', toCollect: 'வர வேண்டிய பணம்', gotPaid: 'பணம் வந்தது',
    paidBack: 'திருப்பிக் கொடுத்தது',
    checkPayment: 'பணம் தர வேண்டியவரிடமிருந்து மட்டுமே, அவர் தர வேண்டிய தொகைக்குள் இருக்க வேண்டும்.',
    remove: 'இதை நீக்கு', addProduct: 'பொருளைச் சேர்க்கவும்', editProduct: 'பொருளை மாற்றவும்',
    name: 'பொருளின் பெயர்', tamilName: 'தமிழில் பெயர் (விருப்பம்)', price: 'விற்கும் விலை (₹)',
    cost: 'செய்யும் செலவு (₹)', stock: 'கையிருப்பு', edit: 'மாற்று', saved: 'சேமிக்கப்பட்டது',
    filter: 'வடிகட்டு', filterAll: 'எல்லாம்', filterWhen: 'எப்போது', filterCustomer: 'வாடிக்கையாளர்', filterFrom: 'இந்தத் தேதி முதல்', filterTo: 'இந்தத் தேதி வரை', filterClear: 'எல்லாப் பதிவுகளையும் காட்டு',
    filterTimes: { '': 'எல்லா நாட்களும்', today: 'இன்று', week: 'கடந்த 7 நாட்கள்', month: 'இந்த மாதம்', lastMonth: 'போன மாதம்', dates: 'தேதிகள்' },
    filterAnyProduct: 'எல்லாம்', filterAnyone: 'எல்லோரும்', noMatches: 'இதற்குப் பொருந்தும் பதிவுகள் இல்லை.',
    showMore: count => `மேலும் ${count} காட்டு`, showOlder: 'பழைய பதிவுகளைக் காட்டு', showLess: 'குறைவாகக் காட்டு',
    changeRecord: 'பதிவை மாற்றவும்', deleteRecord: 'நீக்கு', keepRecord: 'இருக்கட்டும்', deleted: 'நீக்கப்பட்டது',
    deleteNote: 'இந்தப் பதிவை நீக்கவா? இது எழுதப்படாதது போலவே மொத்தம், கையிருப்பு, வர வேண்டிய பணம் மாறும்.',
    paidAlready: 'இந்த விற்பனைக்கு இவர் ஏற்கனவே பணம் கொடுத்திருக்கிறார், அல்லது பொருளைத் திருப்பிக் கொடுத்திருக்கிறார். முதலில் அந்தப் பதிவை மாற்றவும் அல்லது நீக்கவும்.',
    checkPaid: 'இவர் தர வேண்டியதை விட இது அதிகம்.',
    forgotPin: 'PIN மறந்துவிட்டதா?', newPinTitle: 'புதிய PIN', rememberPin: 'PIN நினைவிருக்கிறது', codeLabel: 'மீட்புக் குறியீடு (12 எண்கள்)',
    codeHelp: 'கணக்கைத் தொடங்கும்போதோ சுயவிவரத்தில் புதிதாகப் பெற்றபோதோ நீங்கள் எழுதி வைத்த குறியீடு.',
    badCode: 'மீட்புக் குறியீடு 12 எண்கள் கொண்டது.', wrongCode: 'மொபைல் எண் அல்லது மீட்புக் குறியீடு தவறு.',
    lockedCode: 'பலமுறை தவறான குறியீடு. 15 நிமிடங்கள் கழித்து முயலவும்.',
    recoveryCode: 'மீட்புக் குறியீடு', recoveryHas: 'உங்களிடம் குறியீடு உள்ளது. தொலைந்துவிட்டால் புதியதைப் பெறுங்கள்; பழையது இனி வேலை செய்யாது.',
    recoveryNone: 'உங்களிடம் இன்னும் குறியீடு இல்லை. அது இல்லாமல் மறந்த PIN-ஐ மாற்ற முடியாது.', getCode: 'குறியீட்டைப் பெறு', getNewCode: 'புதிய குறியீட்டைப் பெறு',
    newCodeNote: 'இதைக் காகிதத்தில் எழுதிப் பத்திரமாக வைக்கவும். PIN மறந்துவிட்டால், இதை வைத்துப் புதிய PIN-ஐத் தேர்ந்தெடுக்கலாம்.',
    newCodePrivate: 'இது இப்போது ஒருமுறை மட்டுமே காட்டப்படும். யாரிடமும் சொல்லாதீர்கள்.', wroteItDown: 'எழுதிக்கொண்டேன்', copiedCode: 'நகலெடுத்தாச்சு', noEntries: 'இன்னும் பதிவுகள் இல்லை', noProducts: 'நீங்கள் விற்கும் பொருட்களை, ஒவ்வொன்றின் விலை மற்றும் செலவுடன் சேர்க்கவும்.',
    installTitle: 'Duo Launch-ஐ முகப்புத் திரையில் வையுங்கள்', installWhy: 'அதற்கென ஒரு ஐகான் கிடைக்கும். மற்ற ஆப்களைப் போல முழுத் திரையில் திறக்கும்.', installNow: 'முகப்புத் திரையில் சேர்',
    installIphone: ['Safari-யில் Share பொத்தானைத் தட்டுங்கள். அது தெரியவில்லை என்றால், முதலில் ••• என்பதைத் தட்டுங்கள்.', '“Add to Home Screen” என்பதைத் தேர்ந்தெடுங்கள்.', '“Add” என்பதைத் தட்டுங்கள்.'],
    installAndroid: ['பிரௌசரின் ⋮ மெனுவைத் திறங்கள்.', '“Add to Home screen” அல்லது “Install app” என்பதைத் தேர்ந்தெடுங்கள்.', '“Add” அல்லது “Install” என்பதைத் தட்டுங்கள்.'],
    tipCount: 'குறிப்பு {n} / 3', tipSkip: 'குறிப்புகள் வேண்டாம்', tipNext: 'அடுத்து', tipDone: 'முடிந்தது', tipsAgain: 'முதல் குறிப்புகளை மீண்டும் காட்டு',
    tipTitles: ['ஒரு பொருளைச் சேருங்கள்', 'ஒரு விற்பனையைச் சொல்லுங்கள்', 'ஒரு கேள்வி கேளுங்கள்'], tipWrite: 'ஒரு விற்பனையை எழுதுங்கள்',
    tipProduct: 'பெயர், விலை, செய்ய ஆகும் செலவு ஆகியவற்றைக் கொடுங்கள். உங்கள் லாபத்தை ஆப் கணக்கிடும்.',
    tipSpeak: example => `பெரிய மைக்கைத் தட்டி “${example}” என்று சொல்லுங்கள். சேமிக்கும் முன் நீங்கள் சரிபார்க்கலாம்.`,
    tipType: example => `பெட்டியில் “${example}” என்று எழுதி, ‘அடுத்து’ என்பதைத் தட்டுங்கள். சேமிக்கும் முன் நீங்கள் சரிபார்க்கலாம்.`,
    tipSale: (name, price) => `1 ${name} ${price} ரூபாய்க்கு விற்றேன்`, tipSaleAny: '2 பை 900 ரூபாய்க்கு விற்றேன்',
    tipAsk: 'ஹெட்செட் அணிந்த பெண்ணின் படத்தைத் தட்டி “இந்த வாரம் எவ்வளவு லாபம்?” என்று கேளுங்கள்.',
    addPhoto: 'படம் சேர்க்கவும்', changePhoto: 'படத்தை மாற்று', removePhoto: 'படத்தை நீக்கு',
    photoUnreadable: 'இந்தப் படத்தைத் திறக்க முடியவில்லை. வேறு படத்தைத் தேர்ந்தெடுங்கள்.', photoFailed: 'பொருள் சேமிக்கப்பட்டது, ஆனால் படம் சேமிக்கப்படவில்லை. மீண்டும் முயல, சேமி என்பதைத் தட்டுங்கள்.',
    priceAdvice: 'விலை ஆலோசனை',
    adviceNoCost: 'விலை ஆலோசனை பெற, இதைச் செய்ய ஆகும் செலவைச் சேர்க்கவும்.',
    adviceLoss: (loss, aim, profit) => `ஒவ்வொன்றிலும் ${loss} நஷ்டம். விலை ${aim} என்றால் ஒவ்வொன்றிலும் ${profit} லாபம் கிடைக்கும்.`,
    adviceNothing: (aim, profit) => `இதில் லாபம் எதுவும் இல்லை. விலை ${aim} என்றால் ஒவ்வொன்றிலும் ${profit} லாபம் கிடைக்கும்.`,
    adviceThin: (keeps, aim, profit) => `₹100-\u2060க்கு விற்றால் ${keeps} மட்டுமே மிஞ்சுகிறது. விலை ${aim} என்றால் ஒவ்வொன்றிலும் ${profit} லாபம் கிடைக்கும்.`,
    adviceSoldLow: (soldFor, aim) => `சமீபத்தில் ஒன்றை சுமார் ${soldFor}-\u2060க்கு விற்றிருக்கிறீர்கள். இது உங்கள் விலையைவிடக் குறைவு. ${aim}-\u2060க்குக் கீழே போக வேண்டாம்.`,
    adviceGood: aim => `நல்ல விலை. பேரம் பேசினால் ${aim}-\u2060க்குக் கீழே போக வேண்டாம்.`, adviceGoodOnly: 'நல்ல விலை.',
    usePrice: price => `விலையை ${price} ஆக மாற்று`,
    priceNote: '₹100-க்கு விற்றால் குறைந்தது ₹30 உங்களுக்கு மிஞ்ச வேண்டும் என்ற கணக்கில் இந்த ஆலோசனை. இது பொதுவான கணக்குதான்; மற்றவர்கள் என்ன விலைக்கு விற்கிறார்கள் என்றும் பார்க்கவும். பொருட்கள், பேக்கிங், கரண்ட், உங்கள் உழைப்பு எல்லாவற்றையும் செலவில் சேர்க்கவும்.',
    profitEach: 'ஒன்றுக்கு லாபம்', checkStock: 'கையிருப்பை எண்ணிப் பார்க்கவும்',
    notifications: 'அறிவிப்புகள்', noNotifications: 'புதிதாக எதுவும் இல்லை', markRead: 'படித்ததாகக் குறி', clear: 'நீக்கு',
    runningLow: 'கையிருப்பு குறைகிறது', left: '{n} மீதி உள்ளது', noneLeft: 'தீர்ந்துவிட்டது',
    lowAt: 'இத்தனை மீதி இருக்கும்போது நினைவூட்டு', lowAtNote: 'நினைவூட்டல் வேண்டாம் என்றால் காலியாக விடவும்.',
    fillIn: 'வண்ணமிட்ட இடங்களை நிரப்பவும்.', whoOwes: 'யார் பணம் தர வேண்டும் என்று எழுதுங்கள். அப்போதுதான் அது வர வேண்டிய பணத்தில் தெரியும்.', whichDay: 'எந்த நாள்?', usualPrice: 'வழக்கமான விலை', off: 'தள்ளுபடி', offEach: 'ஒவ்வொன்றுக்கும் தள்ளுபடி', duplicate: 'இந்தப் பெயரில் ஏற்கனவே ஒரு பொருள் உள்ளது.',
    failed: 'சேமிக்க முடியவில்லை. மீண்டும் முயலவும்.', kg: 'கிலோ', g: 'கிராம்', litre: 'லிட்டர்', packet: 'பாக்கெட்', piece: 'துண்டு',
    metre: 'மீட்டர்', ball: 'பந்து', pair: 'ஜோடி', box: 'பெட்டி', bottle: 'பாட்டில்', set: 'செட்', date: 'நாள்',
    profile: 'சுயவிவரம்', logIn: 'உள்நுழை', signUp: 'கணக்கைத் தொடங்கு', tabSignUp: 'புதிய கணக்கு',
    yourName: 'உங்கள் பெயர்', businessName: 'தொழிலின் பெயர்',
    mobile: 'மொபைல் எண்', otherMobile: 'வேறு எண்', pinLogIn: '6 இலக்க PIN', pinSignUp: '6 இலக்க PIN ஒன்றைத் தேர்ந்தெடுக்கவும்',
    private: 'மற்ற உரிமையாளர்கள் உங்கள் பதிவுகளைப் பார்க்க முடியாது. PIN-ஐ யாரிடமும் சொல்லாதீர்கள்.', yourDetails: 'உங்கள் விவரங்கள்',
    changePin: 'PIN-ஐ மாற்று', currentPin: 'இப்போதைய PIN', newPin: 'புதிய 6 இலக்க PIN', logout: 'வெளியேறு',
    leaveTitle: 'வெளியேறவா?', leaveNote: 'நீங்கள் சேமிக்காதவை அழிந்துவிடும்.',
    badMobile: '10 இலக்க மொபைல் எண்ணை உள்ளிடவும்.', badPin: 'PIN 6 எண்களாக இருக்க வேண்டும்.',
    weakPin: 'இந்த PIN-ஐ எளிதில் ஊகிக்கலாம். வேறொன்றைத் தேர்ந்தெடுக்கவும்.', wrongLogin: 'மொபைல் எண் அல்லது PIN தவறு.',
    wrongPin: 'இப்போதைய PIN தவறு.', locked: 'பலமுறை தவறான PIN. 15 நிமிடங்கள் கழித்து முயலவும்.',
    mobileTaken: 'இந்த எண்ணுக்கு ஏற்கனவே கணக்கு உள்ளது. உள்நுழையவும்.', logInAgain: 'மீண்டும் உள்நுழையவும்.',
    collapse: 'மெனுவைச் சுருக்கு', expand: 'மெனுவை விரி',
    speak: 'பேசுங்கள்', orType: 'அல்லது எழுதுங்கள்', stop: 'நிறுத்து', writing: 'எழுதுகிறேன்…',
    micBlocked: 'பேச, இந்தத் தளத்துக்கு மைக்கை அனுமதிக்கவும். தட்டச்சும் செய்யலாம்.',
    micMissing: 'மைக் கிடைக்கவில்லை. தட்டச்சு செய்யவும்.',
    voiceNeedsSecure: 'இந்த போனில் குரலுக்கு பாதுகாப்பான (https) இணைப்பு தேவை. இப்போதைக்கு தட்டச்சு செய்யவும்.',
    ask: 'கேளுங்கள்', askClose: 'மூடு', askTitle: 'உங்கள் தொழிலைப் பற்றிக் கேளுங்கள்', askLabel: 'உங்கள் கேள்வி', askSend: 'கேள்', askExample: 'இந்த வாரம் எவ்வளவு லாபம்?',
    askHello: 'வணக்கம்! உங்கள் தொழிலைப் பற்றி எதையும் தமிழிலோ ஆங்கிலத்திலோ கேளுங்கள். உங்கள் பதிவுகளைப் பார்த்துப் பதில் சொல்கிறேன்.',
    askNote: 'நான் பதில் மட்டுமே சொல்வேன், எதையும் மாற்ற மாட்டேன். எனக்குப் புரியாத கேள்வி, உங்கள் பொருட்களின் பெயர்களுடன் வெளியே உள்ள ஒரு AI சேவைக்குப் போகும். உங்கள் பதிவுகளை அனுப்புவதில்லை.',
    askIdeas: ['இந்த வாரம் எவ்வளவு லாபம்?', 'யார் பணம் தரணும்?', 'எது அதிகமா விக்குது?', 'அடுத்து என்ன செய்யலாம்?',
      'என் விலை சரியா இருக்கா?', 'எது தீர்ந்து போகுது?'],
    askLooking: 'உங்கள் பதிவுகளைப் பார்க்கிறேன்…', askFailed: 'இப்போது பதில் சொல்ல முடியவில்லை. மீண்டும் கேளுங்கள்.', askAi: 'கேள்வியைப் புரிந்துகொண்டது AI. பதில் உங்கள் பதிவுகளிலிருந்து.',
    readAloud: 'கேட்க', goPage: { week: 'இந்த வாரத்தைப் பார்', products: 'பொருட்களைப் பார்', records: 'பதிவுகளைப் பார்', schemes: 'திட்டங்களைப் பார்', loan: 'கணக்கைப் பார்', offer: 'செய்தி எழுது' },
    offerTitle: 'வாடிக்கையாளர்களுக்குச் செய்தி', offerProduct: 'எதைப் பற்றி?', offerGreeting: 'வாழ்த்து மட்டும்', offerOccasion: 'விசேஷம்', offerNoOccasion: 'விசேஷம் இல்லை',
    offerPrice: 'சலுகை விலை (₹, விருப்பம்)', offerWrite: 'எழுது', offerAgain: 'வேறு எழுது', offerWriting: 'எழுதுகிறேன்…',
    offerAi: 'இதை AI எழுதியது. அனுப்பும் முன் படித்து, வேண்டியதை மாற்றுங்கள்.', offerPlain: 'இப்போது AI-ஆல் எழுத முடியவில்லை. இது ஒரு எளிய செய்தி. வேண்டியதை மாற்றுங்கள்.',
    offerChoose: 'ஒரு பொருளையோ விசேஷத்தையோ தேர்ந்தெடுங்கள்.', offerTooHigh: 'சலுகை விலை, வழக்கமான விலையைவிடக் குறைவாக இருக்க வேண்டும்.',
    offerLoss: loss => `இந்த விலையில் ஒவ்வொன்றிலும் ${loss} நஷ்டம்.`, offerNothing: 'இந்த விலையில் லாபம் எதுவும் இல்லை.',
    offerThin: keeps => `இந்த விலையில் ₹100-\u2060க்கு ${keeps} மட்டுமே மிஞ்சும்.`,
    occasions: { PONGAL: 'பொங்கல்', TAMIL_NEW_YEAR: 'தமிழ்ப் புத்தாண்டு', NEW_YEAR: 'புத்தாண்டு', RAMZAN: 'ரம்ஜான்', NAVARATRI: 'நவராத்திரி', DEEPAVALI: 'தீபாவளி', CHRISTMAS: 'கிறிஸ்துமஸ்' },
    listen: 'உங்கள் வாரத்தைக் கேளுங்கள்', gettingVoice: 'தயாராகிறது…',
    listenFailed: 'இப்போது வாசிக்க முடியவில்லை. இங்கே படிக்கலாம்.',
    voiceOff: 'இப்போது குரல் வசதி இல்லை. தட்டச்சு செய்யவும்.',
    voiceUnclear: 'தெளிவாகக் கேட்கவில்லை. மீண்டும் முயலவும்.',
    voiceSilent: 'எதுவும் கேட்கவில்லை. பேசுங்கள் அழுத்தி, போனின் அருகில் பேசவும்.',
    toDark: 'இருள் நிறத்துக்கு மாற்று', toLight: 'வெளிர் நிறத்துக்கு மாற்று',
    seeMore: 'என்ன செய்யும் என்று பாருங்கள்',
    gainsTitle: 'உங்களுக்கு என்ன கிடைக்கும்',
    gain1Title: 'உண்மையான லாபம் தெரியும்', gain1: 'ஒவ்வொரு பொருளிலும் எவ்வளவு லாபம் என்று பாருங்கள். விலை மிகக் குறைவாக இருந்தால் ஆலோசனை கிடைக்கும்.',
    gain2Title: 'பொருள் தீரும் முன் தெரியும்', gain2: 'ஒரு பொருள் குறைந்து வரும்போது நினைவூட்டல் வரும்.',
    gain3Title: 'வர வேண்டிய பணத்தை வசூலியுங்கள்', gain3: 'யார் பணம் தர வேண்டும் என்று பாருங்கள். WhatsApp-இல் அனுப்ப நினைவூட்டல் தயாராக இருக்கும்.',
    gain4Title: 'பில்களும் சலுகைச் செய்திகளும்', gain4: 'பில், ரசீது, வாடிக்கையாளர்களுக்கான பண்டிகைச் செய்திகளைத் தயாரியுங்கள்.',
    gain5Title: 'கேளுங்கள், பதிலைக் கேட்டறியுங்கள்', gain5: '“இந்த வாரம் எவ்வளவு லாபம்?” என்று பேசியோ எழுதியோ கேளுங்கள்.',
    gain6Title: 'அரசுத் திட்டங்களும் வங்கிக் கடனும்', gain6: 'உங்களுக்குப் பொருந்தக்கூடிய அரசுத் திட்டங்களைக் கண்டறியுங்கள். வங்கிக்கான தொழில் சுருக்கத்தைத் தயாரியுங்கள்.',
    kindsTitle: 'நீங்கள் எதைச் செய்து விற்றாலும்',
    kind1: 'தின்பண்டங்கள், இனிப்புகள்', kind2: 'ஊறுகாய், மசாலா', kind3: 'தையல்', kind4: 'குரோஷே, கைவினை', kind5: 'பூக்கள்', kind6: 'நகைகள்', kind7: 'சிறு கடைகள்',
    trustTitle: 'முடிவு எப்போதும் உங்களுடையது',
    trust1: 'நீங்கள் சரி என்று சொல்லும் வரை எதுவும் சேமிக்கப்படாது.', trust2: 'மற்ற உரிமையாளர்கள் உங்கள் பதிவுகளைப் பார்க்க முடியாது.', trust3: 'தமிழுக்கும் ஆங்கிலத்துக்கும் எப்போது வேண்டுமானாலும் மாறலாம்.',
    closing: 'இன்றைய முதல் விற்பனையுடன் தொடங்குங்கள்',
    headline: 'விற்றதைச் சொல்லுங்கள். லாபத்தைப் பாருங்கள்.',
    lead: 'உங்கள் நாளைப் பற்றி தமிழிலோ ஆங்கிலத்திலோ பேசுங்கள், அல்லது எழுதுங்கள். உங்கள் சிறுதொழிலின் கணக்கை Duo Launch பார்த்துக்கொள்ளும். தின்பண்டம், குரோஷே, தையல் என எதுவாக இருந்தாலும் சரி.',
    howTitle: 'ஒரு வரி, உங்கள் கணக்காக மாறும்',
    step1Title: 'உங்கள் நாளைப் பற்றி பேசுங்கள் அல்லது எழுதுங்கள்', step1: '“2 குரோஷே பை 900 ரூபாய்க்கு விற்றேன்” என்பது போல.',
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
/** What Java says about each product's price, by product id. */
let advice = new Map();
let entries = [];
/** How many recent records show before she asks for the rest. */
const entriesShown = 5;
/** How many are fetched at a time. */
const entriesPage = 20;
let allEntries = false;
let entriesWanted = entriesPage;
let olderEntries = false;
/** Which records she wants to see: kind, when, from, to, product and customer. What is missing matches everything. */
let filter = {};
let customers = [];
let owed = [];
let week = null;
let drafts = [];
let originalText = '';
let editing = null;
let adding = false;
let account = null;
let signingUp = false;
/** Choosing a new PIN with her recovery code. */
let resetting = false;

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
  if (response.status === 204) return null;
  return response.headers.get('Content-Type')?.startsWith('audio/') ? response.blob() : response.json();
}

let noticeTimer;

/** Good news leaves by itself. Anything she must act on stays until she taps it or tries again. */
function notice(key) {
  clearTimeout(noticeTimer);
  // An open window would cover the message, so it goes in there.
  const inside = ['change', 'offer'].find(name => $(name).open);
  $('notice').hidden = !key || Boolean(inside);
  $('notice').textContent = key ? t(key) : '';
  lowAlerts([]);
  for (const name of ['change', 'offer']) {
    $(name + 'Problem').hidden = !key || inside !== name;
    $(name + 'Problem').textContent = $('notice').textContent;
  }
  if (key === 'deleted' || key === 'saved' || key === 'copied' || key === 'copiedSummary' || key === 'billSaved') noticeTimer = setTimeout(hideNotice, 3000);
}

function hideNotice() {
  $('notice').hidden = true;
}

let alertTimer;

/** A message of its own for each product running low, below any other notice. Tapping one closes only that one. */
function lowAlerts(low) {
  clearTimeout(alertTimer);
  $('alerts').replaceChildren(...low.slice(0, 3).map(product => {
    const alert = element('div', { onclick: () => alert.remove() },
      element('p', {},
        element('strong', { textContent: productName(product) }),
        element('span', {}, element('i', { textContent: `${t('runningLow')} · ` }), stockLeft(product))),
      element('button', { type: 'button', className: 'plain', textContent: t('clear'), onclick: () => markSeen(true, [product]) }));
    return alert;
  }));
  // More than three would cover the page. The bell has them all.
  if (low.length > 3) $('alerts').append(element('small', { textContent: `+${low.length - 3}` }));
  if (low.length) alertTimer = setTimeout(lowAlerts, 5000, []);
}

/** What she had typed when her login ran out, for when the same person logs in again. Never kept after "Log out". */
let unsent = null;

/** Shows what went wrong. If her login has run out, she logs in again. */
function failed(error, message = 'failed') {
  console.error(error);
  if (error.status !== 401 || !account) return notice(message);
  unsent = { mobile: account.mobile, text: drafts.length ? originalText : $('text').value };
  signedOut();
  goToAccess(false);
  notice('logInAgain');
}

/** Stops double taps from saving twice, and shows any failure. `messages` maps an HTTP status to its text. */
async function submit(form, action, messages = {}) {
  const buttons = form.querySelectorAll('button');
  buttons.forEach(button => button.disabled = true);
  notice();
  try {
    await action();
  } catch (error) {
    failed(error, messages[error.status]);
  } finally {
    buttons.forEach(button => button.disabled = false);
  }
}

function productName(product) {
  return language === 'ta' && product.tamilName || product.name;
}

/** Whether this phone or computer asks for less movement. */
const calm = () => matchMedia('(prefers-reduced-motion: reduce)').matches;

/** Fades from the old look of the whole page to the new one, where the browser can. */
function fade(change) {
  if (calm() || !document.startViewTransition) change();
  else document.startViewTransition(change);
}

function drawTheme() {
  const dark = document.documentElement.dataset.theme === 'dark';
  $('theme').textContent = dark ? '☀' : '☾';
  $('theme').title = t(dark ? 'toLight' : 'toDark');
  $('theme').setAttribute('aria-label', $('theme').title);
  // The phone's own bar at the top matches the app's.
  document.querySelector('meta[name="theme-color"]').content = dark ? '#1f182a' : '#ffffff';
}

/** Opens the profile choices ('me') or the notifications ('bell') and closes the other. With no name, closes both. */
function openMenu(name) {
  for (const menu of ['me', 'bell']) {
    $(menu + 'Menu').hidden = menu !== name;
    $(menu + 'Button').setAttribute('aria-expanded', menu === name);
  }
}

function show(view) {
  if (document.body.dataset.view !== view) {
    stopListening();
    if (speakingTo?.form === 'applyForm') stopRecording(false);
    // On a phone the chat covers the page she chose.
    if (!matchMedia('(min-width: 56rem)').matches) closeAsk();
  }
  if (document.body.dataset.view !== view) scrollTo({ top: 0, behavior: 'instant' });
  document.body.dataset.view = view;
  for (const name of ['welcome', 'records', 'week', 'loan', 'apply', 'bill', 'schemes', 'products', 'profile']) $(name).hidden = name !== view;
  // A bill is opened from Records, so that stays marked in the menu.
  const menu = { bill: 'records', apply: 'loan' }[view] ?? view;
  document.querySelectorAll('nav button').forEach(button =>
    button.toggleAttribute('aria-current', button.dataset.view === menu));
  $('meButton').toggleAttribute('aria-current', view === 'profile');
  openMenu();
  drawTip();
}

/* ---- Three tips on her first visit. Each one shows on its own page until she does it or taps Next. ---- */

const tipViews = ['products', 'records', null];
/** Which tip she is on, or null. Kept on this phone, so she can carry on after closing the app. */
let tip = null;

function goToTip(step) {
  tip = step < tipViews.length ? step : null;
  if (tip === null) localStorage.removeItem('tip');
  else localStorage.setItem('tip', tip);
  if (tip === null) return drawTip();
  show(tipViews[tip] ?? document.body.dataset.view);
  scrollTo({ top: 0, behavior: 'instant' });
  $('tip').focus({ preventScroll: true });
}

/** She did what a tip asked, so the next one comes. */
function tipFollowed(step) {
  if (tip === step) goToTip(step + 1);
}

function drawTip() {
  document.querySelectorAll('.pointed').forEach(node => node.classList.remove('pointed'));
  $('tip').hidden = tip === null || !account || tipViews[tip] !== null && tipViews[tip] !== document.body.dataset.view;
  if ($('tip').hidden) return;
  const first = products[0];
  const sale = first ? t('tipSale')(productName(first), first.price) : t('tipSaleAny');
  $('tipCount').textContent = t('tipCount').replace('{n}', tip + 1);
  $('tipTitle').textContent = tip === 1 && !voiceReady ? t('tipWrite') : t('tipTitles')[tip];
  $('tipText').textContent = [t('tipProduct'), t(voiceReady ? 'tipSpeak' : 'tipType')(sale), t('tipAsk')][tip];
  $('tipSkip').hidden = tip === 2;
  $('tipNext').textContent = t(tip === 2 ? 'tipDone' : 'tipNext');
  $([$('product').hidden ? 'newProduct' : 'product', voiceReady ? 'mic' : 'text', 'askOpen'][tip]).classList.add('pointed');
}

$('tipSkip').onclick = () => goToTip(tipViews.length);
$('tipNext').onclick = () => { notice(); goToTip(tip + 1); };
$('tipsAgain').onclick = () => { notice(); goToTip(0); };

/* ---- Adding the app to her home screen ---- */

/** Android's own offer to install, kept until she taps the button. iPhones have none, so she gets the steps. */
let installOffer = null;

addEventListener('beforeinstallprompt', event => {
  event.preventDefault();
  installOffer = event;
  drawInstall();
});
addEventListener('appinstalled', () => { installOffer = null; $('install').hidden = true; });

function drawInstall() {
  const already = matchMedia('(display-mode: standalone)').matches || navigator.standalone;
  const steps = /iPhone|iPad/.test(navigator.userAgent) ? t('installIphone') : /Android/.test(navigator.userAgent) ? t('installAndroid') : [];
  $('install').hidden = already || !installOffer && !steps.length;
  $('installNow').hidden = !installOffer;
  $('installSteps').hidden = Boolean(installOffer);
  $('installSteps').replaceChildren(...steps.map(step => element('li', { textContent: step })));
}

$('installNow').onclick = async () => {
  const offer = installOffer;
  // Each offer works once.
  installOffer = null;
  await offer.prompt();
  drawInstall();
};

function translate() {
  document.documentElement.lang = language;
  document.querySelectorAll('[data-t]').forEach(node => node.textContent = t(node.dataset.t));
  $('language').textContent = language === 'ta' ? 'EN' : 'அ';
  $('language').title = t('other');
  $('language').setAttribute('aria-label', t('other'));
  drawTheme();
  drawInstall();
  drawTip();
  drawMenu();
  drawAccess();
  $('text').placeholder = t('example');
  $('question').placeholder = t('askExample');
  $('question').setAttribute('aria-label', t('askLabel'));
  $('askClose').title = t('askClose');
  $('askClose').setAttribute('aria-label', t('askClose'));
  drawMic();
  drawChat();
  drawOffer();
  drawProducts();
  drawFilter();
  drawEntries();
  drawOwed();
  drawWeek();
  drawLoan();
  if (account) drawApply();
  drawBill();
  drawSchemes();
  drawDrafts();
  drawRecovery();
}

/** The arrow says what it does in a hint. Collapsed, the icons lose their words, so they get hints too. */
function drawMenu() {
  const open = document.documentElement.dataset.menu !== 'collapsed';
  const hint = t(open ? 'collapse' : 'expand');
  $('collapse').dataset.hint = hint;
  $('collapse').setAttribute('aria-label', hint);
  $('collapse').setAttribute('aria-expanded', open);
  document.querySelectorAll('nav button, #meButton').forEach(button =>
    button.dataset.hint = open ? '' : t(button.querySelector('[data-t]').dataset.t));
}

function drawAccess() {
  const form = $('access');
  $('signUpOnly').hidden = !signingUp;
  for (const name of ['name', 'businessName']) form.elements[name].disabled = !signingUp;
  // A number that logged in here before is shown, not asked for again. The PIN is never kept.
  const known = signingUp ? null : localStorage.getItem('mobile');
  if (known) form.elements.mobile.value = known;
  else if (!$('knownMobile').hidden) form.elements.mobile.value = '';
  $('knownMobile').hidden = !known;
  $('mobileField').hidden = Boolean(known);
  $('knownNumber').textContent = known ?? '';
  form.elements.pin.autocomplete = signingUp ? 'new-password' : 'current-password';
  if (resetting) form.elements.pin.autocomplete = 'new-password';
  $('codeField').hidden = !resetting;
  $('forgotPin').hidden = signingUp || resetting;
  $('accessTitle').textContent = t(resetting ? 'newPinTitle' : signingUp ? 'signUp' : 'logIn');
  $('accessButton').textContent = t(resetting ? 'save' : signingUp ? 'signUp' : 'logIn');
  $('pinLabel').textContent = t(resetting ? 'newPin' : signingUp ? 'pinSignUp' : 'pinLogIn');
  $('accessTabs').hidden = resetting;
  $('rememberPin').hidden = !resetting;
  // The tabs already say which form this is, so the title is only read aloud.
  $('accessTitle').classList.toggle('unseen', !resetting);
  $('tabLogIn').setAttribute('aria-pressed', !signingUp);
  $('tabSignUp').setAttribute('aria-pressed', signingUp);
}

/** Her business name heads every page once she is logged in. */
function drawBusiness() {
  const name = account?.businessName;
  $('business').hidden = !name;
  $('businessTitle').textContent = name ?? '';
  // A Tamil letter can be several characters, so take the first whole one.
  $('badge').textContent = name ? [...new Intl.Segmenter('ta').segment(name)][0].segment.toUpperCase() : '';
}

/** The front page tells her what the app does. Logging in and signing up have their own page. */
function drawFront(entering) {
  $('enter').hidden = !entering;
  document.querySelectorAll('.front').forEach(part => part.hidden = entering);
  $('welcome').classList.toggle('entering', entering);
  scrollTo({ top: 0, behavior: 'instant' });
}

/** Opens the login or sign-up page, ready to type in. The phone's own Back returns to the front page. */
function goToAccess(asNew) {
  signingUp = asNew;
  resetting = false;
  notice();
  drawAccess();
  drawFront(true);
  if (!history.state?.entering) history.pushState({ entering: true }, '');
  $('access').elements[asNew ? 'name' : localStorage.getItem('mobile') ? 'pin' : 'mobile'].focus({ preventScroll: true });
}

function fillProfile() {
  drawBusiness();
  $('details').elements.name.value = account.name;
  $('details').elements.businessName.value = account.businessName;
  $('myMobile').textContent = account.mobile;
  drawRecovery();
}

function drawRecovery() {
  $('recoveryStatus').textContent = t(account?.hasRecoveryCode ? 'recoveryHas' : 'recoveryNone');
  $('recoveryButton').textContent = t(account?.hasRecoveryCode ? 'getNewCode' : 'getCode');
}

/** Shows a new code once, in fours so it is easy to copy onto paper. It is not kept on the page. */
function showNewCode(code) {
  $('codeDigits').textContent = code.match(/.{4}/g).join(' ');
  $('newCode').showModal();
  $('newCode').querySelector('form').focus();
}

$('newCode').onclose = () => $('codeDigits').textContent = '';
$('copyCode').onclick = async () => {
  try {
    await navigator.clipboard.writeText($('codeDigits').textContent);
    $('copyCode').textContent = t('copiedCode');
    setTimeout(() => $('copyCode').textContent = t('copy'), 2000);
  } catch (error) {
    // She can still write it down.
    console.error(error);
  }
};

async function signedIn(details) {
  // The code is only for showing now, so it isn't kept with the rest.
  const { recoveryCode, ...kept } = details;
  account = kept;
  // Someone else's tips on this phone aren't hers.
  if (localStorage.getItem('mobile') !== account.mobile) localStorage.removeItem('tip');
  localStorage.setItem('mobile', account.mobile);
  fillProfile();
  if (unsent?.mobile === account.mobile) $('text').value = unsent.text;
  unsent = null;
  await refresh();
  document.querySelector('nav').hidden = $('me').hidden = $('askOpen').hidden = false;
  placeAsk();
  const saved = localStorage.getItem('tip');
  tip = saved === null ? null : Number(saved);
  show(products.length ? 'records' : 'products');
  api('voice').then(status => voiceReady = status.ready, () => voiceReady = false).finally(() => { drawMic(); drawListen(); drawTip(); });
}

/** Clears everything from the page, so the next person on this phone sees none of it. Only her mobile number stays, for the next login. */
function signedOut() {
  stopRecording(false);
  speakingTo = null;
  stopListening();
  if (heard) URL.revokeObjectURL(heard.url);
  heard = null;
  chat = [];
  offerDraft = null;
  application = {};
  for (const id of ['applyFields', 'applySheet']) $(id).replaceChildren();
  voiceReady = false;
  week = null;
  for (const id of ['weekWords', 'weekTiles', 'weekBars', 'weekTable', 'weekBest']) $(id).replaceChildren();
  account = null;
  tip = null;
  forgetPhoto();
  products = [];
  advice = new Map();
  entries = [];
  customers = [];
  clearFilter();
  openFilter(false);
  olderEntries = false;
  changing = null;
  document.querySelectorAll('dialog[open]').forEach(dialog => dialog.close());
  drafts = [];
  summary = null;
  bill = billImage = null;
  schemeAnswers = {};
  schemeMatches = null;
  drawSchemes();
  originalText = '';
  signingUp = resetting = false;
  document.querySelectorAll('form').forEach(form => form.reset());
  for (const id of ['sales', 'spending', 'myMobile']) $(id).textContent = '';
  editProduct(null);
  drawBusiness();
  translate();
  closeAsk();
  document.querySelector('nav').hidden = $('me').hidden = $('askOpen').hidden = true;
  drawFront(false);
  show('welcome');
}

const isPin = value => /^[0-9]{6}$/.test(value);

/** One more than she sees, to know whether there are older ones. */
const entriesPath = () => `entries?${new URLSearchParams({ limit: entriesWanted + 1, ...filterQuery() })}`;

/** Nothing if she has changed what she wants to see meanwhile: those records are on their way. */
async function loadEntries() {
  const path = entriesPath();
  const list = await api(path);
  return path === entriesPath() ? list : null;
}

function keepEntries(list) {
  if (!list) return;
  olderEntries = list.length > entriesWanted;
  entries = list.slice(0, entriesWanted);
}

async function refresh() {
  const [productList, entryList, today, owedList, weekData, adviceList, customerList] = await Promise.all([api('products'), loadEntries(),
    api('entries/today'), api('entries/owed'), api('entries/week'), api('pricing'), api('entries/customers')]);
  customers = customerList;
  advice = new Map(adviceList.map(one => [one.productId, one]));
  products = productList;
  keepEntries(entryList);
  owed = owedList;
  week = weekData;
  drawOwed();
  drawWeek();
  $('sales').textContent = rupees(today.sales);
  $('spending').textContent = rupees(today.spending);
  drawProducts();
  drawFilter();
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
  drawTip();
  const has = newPhoto || editing?.photo && !photoRemoved;
  $('photoNow').replaceChildren(picture(newPhoto?.url ?? (has ? photoOf(editing) : null)));
  $('choosePhoto').textContent = t(has ? 'changePhoto' : 'addPhoto');
  $('removePhoto').hidden = !has;
}

/** The photo she has chosen but not saved yet, as { blob, url }. */
let newPhoto = null;
let photoRemoved = false;
/** Resolves once the chosen photo is ready, to false if it can't be opened. A big one takes a slow phone a moment. */
let photoReady = Promise.resolve(true);

const photoOf = product => product.photo ? `/api/products/${product.id}/photo?v=${product.photo}` : null;

const drawings = {
  parcel: 'M4 8l8-4 8 4v8l-8 4-8-4zM4 8l8 4 8-4M12 12v8',
  basket: 'M4 10h16l-2 9H6zM8 10l3-6M16 10l-3-6M10 13v3M14 13v3',
  money: 'M3 6h18v12H3zM9 9h6M9 11.5h6M9 9h2c3.5 0 3.5 5 0 5H9.5l3.5 2.5'
};

/** A product's picture, or a plain drawing when there is none. The name is always beside it. */
function picture(url, drawing = 'parcel') {
  const drawn = () => element('span', { className: 'picture none', innerHTML:
    `<svg viewBox="0 0 24 24" aria-hidden="true"><path d="${drawings[drawing]}"/></svg>` });
  if (!url) return drawn();
  const image = element('img', { className: 'picture', src: url, alt: '', width: 56, height: 56 });
  image.onerror = () => image.replaceWith(drawn());
  return image;
}

/** The product in one of her records, even if she has renamed it since. */
const productOf = (productId, name) => products.find(candidate => candidate.id === productId) ?? products.find(candidate => candidate.name === name);

function pictureFor(productId, name) {
  const product = productOf(productId, name);
  return picture(product && photoOf(product));
}

function forgetPhoto() {
  if (newPhoto) URL.revokeObjectURL(newPhoto.url);
  newPhoto = null;
  photoRemoved = false;
  photoReady = Promise.resolve(true);
}

/** The middle of the photo as a small square. Drawing it again also leaves out where it was taken. */
async function smallPhoto(file) {
  const url = URL.createObjectURL(file);
  try {
    const image = element('img', { src: url });
    await image.decode();
    const side = Math.min(image.naturalWidth, image.naturalHeight);
    const canvas = element('canvas', { width: 480, height: 480 });
    const draw = canvas.getContext('2d');
    // Behind a see-through picture, or it would turn black.
    draw.fillStyle = '#fff';
    draw.fillRect(0, 0, 480, 480);
    draw.drawImage(image, (image.naturalWidth - side) / 2, (image.naturalHeight - side) / 2, side, side, 0, 0, 480, 480);
    const blob = await new Promise(done => canvas.toBlob(done, 'image/jpeg', .82));
    if (!blob) throw new Error('No picture');
    return { blob, url: URL.createObjectURL(blob) };
  } finally {
    URL.revokeObjectURL(url);
  }
}

$('choosePhoto').onclick = () => $('photoFile').click();
$('photoFile').onchange = () => {
  const [file] = $('photoFile').files;
  // So that choosing the same one again still counts.
  $('photoFile').value = '';
  if (!file) return;
  notice();
  const ready = photoReady = smallPhoto(file).then(photo => {
    // She may have closed the form, or chosen another photo, meanwhile.
    if (photoReady !== ready) {
      URL.revokeObjectURL(photo.url);
      return true;
    }
    if (newPhoto) URL.revokeObjectURL(newPhoto.url);
    newPhoto = photo;
    photoRemoved = false;
    drawProductForm();
    return true;
  }, error => {
    console.error(error);
    if (photoReady !== ready) return true;
    photoReady = Promise.resolve(true);
    notice('photoUnreadable');
    return false;
  });
};
$('removePhoto').onclick = () => {
  forgetPhoto();
  photoRemoved = Boolean(editing?.photo);
  drawProductForm();
  $('choosePhoto').focus();
};

async function savePhoto(product) {
  try {
    if (newPhoto) {
      const form = new FormData();
      form.append('photo', newPhoto.blob, 'photo.jpg');
      await api(`products/${product.id}/photo`, form);
    } else if (photoRemoved) {
      await api(`products/${product.id}/photo`, null, 'DELETE');
    }
  } catch (error) {
    // The product itself is saved, so the next try changes it instead of adding it twice.
    editing = product;
    await refresh().catch(console.error);
    drawProductForm();
    throw Object.assign(error, error.status !== 401 && { status: 'photo' });
  }
}

/** How many are left. Below zero means a batch was never written down, so she is asked to count. */
function stockLeft({ stock }) {
  return stock < 0 ? t('checkStock') : stock === 0 ? t('noneLeft') : t('left').replace('{n}', stock);
}

const lowProducts = () => products.filter(product => product.low).sort((a, b) => a.stock - b.stock);

/**
 * What she has already read or cleared, kept on this device by product: the stock at that time, and whether it was cleared.
 * Selling more of it, or running low again after a new batch, makes it new again.
 */
let seen = JSON.parse(localStorage.getItem('seenLow') ?? '{}');

function keepSeen() {
  localStorage.setItem('seenLow', JSON.stringify(seen));
}

/** Forgets what is no longer low, and follows stock that went up a little, so the next sale counts as new. */
function updateSeen() {
  for (const product of products) {
    if (!product.low) delete seen[product.id];
    else if (seen[product.id]?.stock < product.stock) seen[product.id].stock = product.stock;
  }
  keepSeen();
}

const isNew = product => !seen[product.id] || product.stock < seen[product.id].stock;

function markSeen(cleared, low = lowProducts()) {
  for (const { id, stock } of low) seen[id] = { stock, cleared: cleared || !!seen[id]?.cleared && seen[id].stock <= stock };
  keepSeen();
  drawBell();
  $('bellButton').focus({ preventScroll: true });
}

/** The bell counts what is newly running low, which Java decides. Read ones stay in the list until cleared or restocked. */
function drawBell() {
  updateSeen();
  const low = lowProducts().filter(product => isNew(product) || !seen[product.id].cleared);
  const count = low.filter(isNew).length;
  $('bellCount').hidden = !count;
  $('bellCount').textContent = count;
  $('bellButton').title = t('notifications');
  $('bellButton').setAttribute('aria-label', t('notifications') + (count ? `: ${count}` : ''));
  $('bellActions').hidden = !low.length;
  $('bellRead').hidden = !count;
  $('bellList').replaceChildren(...low.map(product => element('button', {
    type: 'button',
    className: isNew(product) ? 'new' : '',
    onclick: () => {
      notice();
      show('products');
      editProduct(product);
    }
  },
    element('strong', { textContent: productName(product) }),
    element('small', { textContent: `${t('runningLow')} · ${stockLeft(product)}` }))));
  if (!low.length) $('bellList').append(element('p', { textContent: t('noNotifications') }));
}

/** What the records just saved left low, to tell her at once. `before` is the products as they were. */
function justRanLow(before) {
  return lowProducts().filter(product => product.stock < before.find(({ id }) => id === product.id)?.stock);
}

/** The advice for a product. It stays in view when she earns too little, with a button that fills in a better price for her to save. Otherwise it opens with a tap. */
function priceAdvice(product) {
  const found = advice.get(product.id);
  if (!found) return [];
  const { level, keeps, soldFor, loss, aim, profitAtAim } = found;
  const bad = level === 'LOSS' || level === 'THIN';
  const words = {
    NO_COST: () => t('adviceNoCost'),
    LOSS: () => loss ? t('adviceLoss')(rupees(loss), rupees(aim), rupees(profitAtAim)) : t('adviceNothing')(rupees(aim), rupees(profitAtAim)),
    THIN: () => t('adviceThin')(rupees(keeps), rupees(aim), rupees(profitAtAim)),
    SOLD_LOW: () => t('adviceSoldLow')(rupees(soldFor), rupees(aim)),
    GOOD: () => aim < product.price ? t('adviceGood')(rupees(aim)) : t('adviceGoodOnly')
  }[level]();
  if (!bad && level !== 'SOLD_LOW') {
    return [element('details', {}, element('summary', { textContent: t('priceAdvice') }), element('small', { className: 'advice', textContent: words }))];
  }
  return [
    element('small', { className: 'advice warn', textContent: words }),
    bad ? element('button', { type: 'button', className: 'plain use-price', textContent: t('usePrice')(rupees(aim)), onclick: () => {
      editProduct(product);
      $('product').elements.price.value = aim;
      $('product').elements.price.focus();
    } }) : ''];
}

function drawProducts() {
  drawProductForm();
  drawBell();
  $('productList').replaceChildren(...products.map(product => element('li', {},
    picture(photoOf(product)),
    element('div', {},
      element('strong', { textContent: productName(product) }),
      element('small', { className: product.low ? 'low' : '', textContent:
        `${t('stock')}: ${product.stock}${product.stock < 0 ? ' · ' + t('checkStock') : product.low ? ' · ' + t('runningLow') : ''}` }),
      element('small', { textContent: `${t('profitEach')}: ${rupees(product.price - product.cost)}` }),
      ...priceAdvice(product)),
    element('button', { type: 'button', textContent: t('edit'), onclick: () => editProduct(product) }))));
  $('priceNote').hidden = !products.length;
  if (!products.length) $('productList').append(element('li', { className: 'empty', textContent: t('noProducts') }));
}

/** A sale's item and how many, in the language on screen. */
function soldItem({ productId, item, quantity, unit }) {
  const product = productOf(productId, item);
  const count = [quantity, unit && (t(unit) || unit)].filter(part => part != null && part !== '').join(' ');
  return `${product ? productName(product) : item} × ${count}`;
}

const moneyOut = entry => entry.type === 'PURCHASE' || entry.type === 'RETURN';

/** Where the worth of a return goes: off what the customer owes, and the rest back to them in money. */
function returnedMoney(amount, off, offWords, backWords) {
  const back = amount - off;
  return [off > 0 && `${rupees(off)} ${t(offWords)}`, back > 0 && `${rupees(back)} ${t(backWords)}`].filter(Boolean).join(' · ');
}

function drawEntries() {
  $('entries').replaceChildren(...(allEntries ? entries : entries.slice(0, entriesShown)).map(entry => {
    const amount = [entry.quantity, entry.unit && (t(entry.unit) || entry.unit)].filter(part => part != null).join(' ');
    const product = productOf(entry.productId, entry.itemName);
    return element('li', {},
      entry.type === 'PURCHASE' ? picture(null, 'basket') : entry.type === 'PAYMENT' ? picture(null, 'money') : pictureFor(entry.productId, entry.itemName),
      element('div', {},
        element('strong', { textContent: product && entry.type !== 'PURCHASE' ? productName(product) : entry.itemName }),
        element('small', { textContent: [t(entry.type), amount, day(entry.entryDate)].filter(Boolean).join(' · ') }),
        entry.type !== 'PAYMENT' && (entry.customer || entry.owed) ? element('small', { textContent: [entry.customer,
          entry.owed ? `${t('owes')} ${rupees(entry.owed)}` : ''].filter(Boolean).join(' · ') }) : '',
        entry.type === 'RETURN' ? element('small', { textContent: returnedMoney(entry.amount, entry.takenOff, 'wasOff', 'wasGivenBack') }) : '',
        entry.restocked === false ? element('small', { textContent: t('notRestocked') }) : '',
        entry.paidFor?.length ? element('small', { textContent: `${t('paidForCol')}: ${entry.paidFor.map(soldItem).join(', ')}` }) : ''),
      element('div', { className: 'amount' },
        element('span', { className: `money ${moneyOut(entry) ? 'out' : 'in'}`, textContent: entry.amount == null ? '' : (moneyOut(entry) ? '−' : '+') + rupees(entry.amount) }),
        element('div', { className: 'links' },
          entry.type === 'SALE' ? element('button', { type: 'button', className: 'plain', textContent: t('viewBill'), onclick: () => openBill(entry.id) })
            : entry.type === 'PAYMENT' ? element('button', { type: 'button', className: 'plain', textContent: t('viewReceipt'), onclick: () => openBill(entry.id, 'receipt') }) : '',
          element('button', { type: 'button', className: 'plain', textContent: t('edit'), onclick: () => openChange(entry) }))));
  }));
  if (!entries.length) $('entries').append(element('li', { className: 'empty', textContent: t(filterCount() ? 'noMatches' : 'noEntries') }));
  const more = entries.length - entriesShown;
  $('moreEntries').hidden = allEntries ? !olderEntries : more <= 0;
  $('moreEntries').textContent = allEntries ? t('showOlder') : t('showMore')(more);
  $('fewerEntries').hidden = !allEntries || more <= 0;
}

$('moreEntries').onclick = async () => {
  if (!allEntries) {
    allEntries = true;
    return drawEntries();
  }
  $('moreEntries').disabled = true;
  entriesWanted += entriesPage;
  const path = entriesPath();
  try {
    keepEntries(await loadEntries());
    drawEntries();
  } catch (error) {
    if (path === entriesPath()) entriesWanted -= entriesPage;
    failed(error);
  } finally {
    $('moreEntries').disabled = false;
  }
};
$('fewerEntries').onclick = () => {
  allEntries = false;
  entriesWanted = entriesPage;
  olderEntries ||= entries.length > entriesPage;
  entries = entries.slice(0, entriesPage);
  drawEntries();
  // The list just got shorter above the button, so bring her back to it.
  $('moreEntries').scrollIntoView({ block: 'center' });
};

/** What the server needs to know about the filter. */
function filterQuery() {
  const now = new Date();
  const firstOfMonth = 1 - now.getDate();
  const daysLastMonth = new Date(now.getFullYear(), now.getMonth(), 0).getDate();
  const [from, to] = {
    today: [isoDay(0), isoDay(0)],
    week: [isoDay(-6), isoDay(0)],
    month: [isoDay(firstOfMonth), isoDay(0)],
    lastMonth: [isoDay(firstOfMonth - daysLastMonth), isoDay(firstOfMonth - 1)],
    dates: [filter.from, filter.to]
  }[filter.when] ?? [];
  const query = { type: filter.kind, productId: filter.product, customer: filter.customer, from, to };
  return Object.fromEntries(Object.entries(query).filter(([, value]) => value));
}

const filterCount = () => ['kind', 'product', 'customer'].filter(key => filter[key]).length
  + (filter.when && (filter.when !== 'dates' || filter.from || filter.to) ? 1 : 0);

function openFilter(open) {
  $('filter').hidden = !open;
  $('filterOpen').setAttribute('aria-expanded', open);
}

/** Back to her latest few records. */
function clearFilter() {
  filter = {};
  allEntries = false;
  entriesWanted = entriesPage;
}

function drawFilter() {
  const count = filterCount();
  $('filterOpen').querySelector('span').textContent = t('filter') + (count ? ` · ${count}` : '');
  $('filterOpen').classList.toggle('on', count > 0);
  $('filterKinds').setAttribute('aria-label', t('kind'));
  for (const button of $('filterKinds').children) button.setAttribute('aria-pressed', button.dataset.kind === (filter.kind ?? ''));
  const fill = (id, value, options) => {
    $(id).replaceChildren(...options.map(([value, textContent]) => element('option', { value, textContent })));
    $(id).value = value ?? '';
  };
  fill('filterWhen', filter.when, Object.entries(t('filterTimes')));
  fill('filterProduct', filter.product, [['', t('filterAnyProduct')], ...products.map(product => [product.id, productName(product)])]);
  // The one she chose stays, even if her last record with that name has just gone.
  const names = filter.customer && !customers.includes(filter.customer) ? [filter.customer, ...customers] : customers;
  fill('filterCustomer', filter.customer, [['', t('filterAnyone')], ...names.map(name => [name, name])]);
  $('filterProductBox').hidden = !products.length || !filterFits.product(filter.kind);
  $('filterCustomerBox').hidden = !names.length || !filterFits.customer(filter.kind);
  $('filterDates').hidden = filter.when !== 'dates';
  $('filterFrom').value = filter.from ?? '';
  $('filterTo').value = $('filterFrom').max = filter.to ?? '';
  $('filterTo').min = filter.from ?? '';
  $('filterClear').hidden = !count;
}

/** What she buys isn't one of her products, a payment is for money owed, and nobody is named for what she makes. */
const filterFits = {
  product: kind => kind !== 'PURCHASE' && kind !== 'PAYMENT',
  customer: kind => kind !== 'PURCHASE' && kind !== 'MADE'
};

async function changeFilter(changes) {
  const before = { filter, allEntries, entriesWanted };
  const wanted = { ...filter, ...changes };
  for (const key of ['product', 'customer']) if (!filterFits[key](wanted.kind)) wanted[key] = '';
  clearFilter();
  filter = wanted;
  // She asked for these, so they aren't cut to the first few.
  allEntries = filterCount() > 0;
  drawFilter();
  try {
    const list = await loadEntries();
    if (filter !== wanted) return;
    keepEntries(list);
    drawEntries();
  } catch (error) {
    // The list still shows what it did, so the filter goes back to match it.
    if (filter === wanted) ({ filter, allEntries, entriesWanted } = before);
    drawFilter();
    failed(error);
  }
}

$('filterOpen').onclick = () => openFilter($('filter').hidden);
$('filterKinds').onclick = event => {
  const button = event.target.closest('button');
  if (button) changeFilter({ kind: button.dataset.kind });
};
$('filterWhen').onchange = event => changeFilter({ when: event.target.value, from: '', to: '' });
$('filterProduct').onchange = event => changeFilter({ product: event.target.value });
$('filterCustomer').onchange = event => changeFilter({ customer: event.target.value });
$('filterFrom').onchange = event => changeFilter({ from: event.target.value });
$('filterTo').onchange = event => changeFilter({ to: event.target.value });
$('filterClear').onclick = () => {
  changeFilter({ kind: '', when: '', from: '', to: '', product: '', customer: '' });
  $('filterOpen').focus();
};

/** The saved record she is correcting, as a line she can edit, with its id. */
let changing = null;

function openChange(entry) {
  notice();
  const product = productOf(entry.productId, entry.itemName);
  changing = { ...entry, saved: true, problems: [], productId: entry.type === 'PURCHASE' ? null : entry.productId ?? product?.id ?? null };
  changing.amountTyped = changing.amount != null && !(product && changing.amount === product.price * changing.quantity);
  $('changeTitle').textContent = t('changeRecord');
  askDelete(false);
  drawChange();
  $('change').showModal();
  $('change').querySelector('form').focus();
}

function drawChange() {
  if (changing) $('changeLine').replaceChildren(draftLine(changing, drawChange));
}

/** Deleting can't be undone, so it asks once more, in the same window. */
function askDelete(asking) {
  $('changeLine').hidden = $('changeActions').hidden = asking;
  $('deleteSure').hidden = !asking;
}

/** Saves or deletes, then shows what it changed. */
function finishChange(action, done) {
  submit($('change').querySelector('form'), async () => {
    await action();
    $('change').close();
    const before = products;
    await refresh();
    notice(done);
    lowAlerts(justRanLow(before));
  }, { 400: changing.type === 'PAYMENT' ? 'checkPaid' : 'failed', 409: changing.type === 'PAYMENT' ? 'checkPaid' : 'paidAlready' });
}

$('change').onclose = () => { changing = null; };
$('cancelChange').onclick = () => { $('change').close(); notice(); };
$('deleteEntry').onclick = () => { notice(); askDelete(true); };
$('keepEntry').onclick = () => { notice(); askDelete(false); };
$('deleteNow').onclick = () => {
  const { id } = changing;
  finishChange(() => api(`entries/${id}`, null, 'DELETE'), 'deleted');
};
$('change').querySelector('form').onsubmit = event => {
  event.preventDefault();
  if (!isComplete(changing)) {
    drawChange();
    return notice(owesUnnamed(changing) ? 'whoOwes' : 'fillIn');
  }
  const { id } = changing;
  const line = toLine(changing);
  finishChange(() => api(`entries/${id}`, line, 'PUT'), 'saved');
};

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
      draft.showReturned?.();
      draft.showDiscount?.();
      event.target.classList.remove('ask');
    }
  });
}

/** The discount she said, taken off the usual price. Null when more comes off than the whole price. */
function lessDiscount(usual, draft) {
  const { value, percent, each } = draft.discount;
  const left = Math.round((usual - (percent ? usual * value / 100 : each ? value * draft.quantity : value)) * 100) / 100;
  return left < 0 ? null : left;
}

/** Says why the amount is lower: "Usual price ₹2,250, 10% off". Goes away once she types an amount herself. */
function discountNote(draft) {
  const note = element('small', { className: 'where-to' });
  draft.showDiscount = () => {
    const product = products.find(candidate => candidate.id === draft.productId);
    if (draft.amountTyped || !product || !draft.quantity) return note.textContent = '';
    const { value, percent, each } = draft.discount;
    note.textContent = `${t('usualPrice')} ${rupees(product.price * draft.quantity)}, ${percent ? `${value}%` : rupees(value)} ${t(each ? 'offEach' : 'off')}`;
  };
  draft.showDiscount();
  return note;
}

/** Fills in price × quantity after a correction, unless she gave an amount herself. */
function suggestAmount(draft) {
  const product = products.find(candidate => candidate.id === draft.productId);
  if (draft.type !== 'SALE' && draft.type !== 'RETURN' || draft.amountTyped || !product || !draft.quantity) return;
  // Something that came back is worth what the customer paid for it, which may not be today's price.
  const price = draft.type === 'RETURN' && draft.paidEach?.productId === product.id ? draft.paidEach.price : product.price;
  draft.amount = Math.round(price * draft.quantity * 100) / 100;
  if (draft.discount && draft.type === 'SALE') draft.amount = lessDiscount(draft.amount, draft);
  if (draft.amountInput) {
    draft.amountInput.value = draft.amount ?? '';
    draft.amountInput.classList.toggle('ask', draft.amount == null);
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
  $('readByAi').hidden = !drafts.some(draft => draft.ai);
  $('lines').replaceChildren(...drafts.map(draft => draftLine(draft, drawDrafts)));
}

/** The boxes for one line, new or already saved. `redraw` runs when a choice changes which boxes it needs. */
function draftLine(draft, redraw) {
  // A saved payment stays a payment from the same customer, and a return stays a return. If that was wrong, she deletes it.
  const paid = draft.saved && draft.type === 'PAYMENT';
  const cameBack = draft.saved && draft.type === 'RETURN';
  const kinds = paid || cameBack ? [draft.type] : draft.saved ? ['SALE', 'PURCHASE', 'MADE'] : ['SALE', 'PURCHASE', 'MADE', 'RETURN', 'PAYMENT'];
  const type = select(draft.type, t('chooseType'), kinds.map(key => [key, t(key)]), event => {
    draft.type = event.target.value || null;
    suggestAmount(draft);
    redraw();
  });
  type.disabled = paid || cameBack;
  draft.showReturned = draft.showDiscount = null;
  const heading = element('div', { className: 'row' }, field(t('kind'), type));
  const line = element('div', { className: 'line' }, heading);
  type.setAttribute('aria-label', t('chooseType'));
  if (!draft.type) type.classList.add('ask');

  if (paid) {
    heading.append(field(t('whoPaid'), element('input', { value: draft.customer, disabled: true })));
    draft.amountInput = numberInput(draft, 'amount', 0);
    draft.amountInput.classList.toggle('ask', !(draft.amount > 0));
    line.append(element('div', { className: 'row' }, field(t('amount'), draft.amountInput)), dateRow(draft));
    return line;
  }

  if (draft.type === 'PAYMENT') {
    // Only someone who owes her can pay, so she picks from them. The name she said may be in another script.
    const known = owed.find(entry => owedBy(draft.customer) && entry.customer.toLowerCase().trim().replace(/\s+/g, ' ')
      === draft.customer.toLowerCase().trim().replace(/\s+/g, ' '));
    if (!known && draft.customer) draft.heard = draft.customer;
    const payer = select(known?.customer ?? (owed.length === 1 && draft.heard ? owed[0].customer : null), t('chooseCustomer'),
      owed.map(entry => [entry.customer, entry.customer]), event => {
        draft.customer = event.target.value || null;
        redraw();
      });
    draft.customer = payer.value || null;
    payer.classList.toggle('ask', !draft.customer);
    heading.append(field(draft.heard && !known ? `${t('whoPaid')} “${draft.heard}”` : t('whoPaid'), payer));
    draft.amountInput = numberInput(draft, 'amount', 0);
    draft.amountInput.classList.toggle('ask', !(draft.amount > 0) || draft.amount > owedBy(draft.customer));
    // What they owe sits by the amount, where she needs it, so the name box stays short enough for a phone.
    const owes = owedBy(draft.customer);
    line.append(element('div', { className: 'row' },
      field(owes ? `${t('amount')} · ${t('owes')} ${rupees(owes)}` : t('amount'), draft.amountInput)), dateRow(draft),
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
      redraw();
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
    row.append(field(t(draft.type === 'RETURN' ? 'worth' : 'amount'), draft.amountInput));
  }
  line.append(row);
  if (draft.type === 'SALE' && draft.discount) line.append(discountNote(draft));
  if (draft.type === 'RETURN') line.append(...returnBoxes(draft));
  if (draft.type === 'SALE') {
    const customer = element('input', { value: draft.customer ?? '', maxLength: 100, autocomplete: 'off',
      oninput: event => { draft.customer = event.target.value; } });
    const owed = numberInput(draft, 'owed', 0);
    owed.classList.toggle('ask', draft.owed != null && draft.amount != null && draft.owed > draft.amount);
    const askWho = () => customer.classList.toggle('ask', owesUnnamed(draft));
    askWho();
    customer.addEventListener('input', askWho);
    owed.addEventListener('input', askWho);
    line.append(element('div', { className: 'row' }, field(t('customer'), customer), field(t('owed'), owed)));
  }
  line.append(dateRow(draft));
  if (!draft.saved) line.append(removeButton(draft));
  return line;
}

/** Who brought it back, where the money goes, and whether it can be sold again. */
function returnBoxes(draft) {
  if (!draft.paidEach && draft.productId && draft.quantity > 0 && draft.amount > 0) {
    draft.paidEach = { productId: draft.productId, price: draft.amount / draft.quantity };
  }
  const customer = element('input', { value: draft.customer ?? '', maxLength: 100, autocomplete: 'off',
    oninput: event => { draft.customer = event.target.value; draft.showReturned(); } });
  const money = element('small', { className: 'where-to' });
  // A saved return gave some of this debt back already, so it counts as still owed while she corrects it.
  const before = draft.customer;
  draft.showReturned = () => {
    const owes = owedBy(draft.customer) + (draft.saved && draft.customer === before ? draft.takenOff ?? 0 : 0);
    money.textContent = draft.amount > 0 ? returnedMoney(draft.amount, Math.min(draft.amount, owes), 'offOwed', 'givenBack') : '';
  };
  draft.showReturned();
  const restocked = element('input', { type: 'checkbox', checked: draft.restocked !== false,
    onchange: event => { draft.restocked = event.target.checked; } });
  return [element('div', { className: 'row' }, field(t('whoReturned'), customer)), money,
    element('label', { className: 'tick' }, restocked, element('span', { textContent: t('backInStock') }))];
}

function dateRow(draft) {
  const date = element('input', { type: 'date', className: draft.askDay ? 'ask' : '',
    value: draft.askDay ? '' : draft.entryDate ?? isoDay(0), max: isoDay(0),
    // An old record may keep its own day.
    min: draft.saved && draft.entryDate < isoDay(-31) ? draft.entryDate : isoDay(-31),
    required: true, onchange: event => {
      draft.entryDate = event.target.value || null;
      draft.askDay = !draft.entryDate;
      event.target.classList.toggle('ask', draft.askDay);
    } });
  return element('div', { className: 'row' }, field(t(draft.askDay ? 'whichDay' : 'date'), date));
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
      element('small', { textContent: `${t('owes')} ${rupees(entry.amount)}` }),
      // What it is for. How much of it each sale is only helps when there are several.
      ...entry.sales.map(sale => element('div', { className: 'owed-sale' }, pictureFor(sale.productId, sale.item), element('small', { textContent:
        [soldItem(sale), day(sale.date), entry.sales.length > 1 && rupees(sale.owed)].filter(Boolean).join(' · ') })))),
    element('div', { className: 'buttons' },
      element('button', { type: 'button', textContent: t('remind'), onclick: () => openReminder(entry) }),
      element('button', { type: 'button', textContent: t('gotPaid'), onclick: () => {
        notice();
        originalText = '';
        drafts = [{ type: 'PAYMENT', customer: entry.customer, amount: entry.amount, problems: [] }];
        drawDrafts();
        $('check').scrollIntoView({ block: 'nearest' });
      } })))));
}

let reminding = null;

/** A short, polite message asking a customer to pay. She picks who gets it, in WhatsApp or her share menu. */
function reminderText(entry, lang) {
  const on = date => new Date(date + 'T00:00').toLocaleDateString(lang === 'ta' ? 'ta-IN' : 'en-IN', { day: 'numeric', month: 'short' });
  const name = item => {
    const product = products.find(candidate => candidate.name === item);
    return lang === 'ta' && product?.tamilName || item;
  };
  const amount = rupees(entry.amount);
  const sales = entry.sales;
  const from = `${account.name}, ${account.businessName}`;
  const items = [...new Set(sales.map(sale => name(sale.item)))].join(', ');
  if (lang === 'ta') {
    const what = !sales.length ? ''
      : sales.length === 1 ? `${on(sales[0].date)} அன்று வாங்கிய ${items}-க்கு `
      : `${on(sales[0].date)} முதல் வாங்கிய ${items}-க்கு `;
    return `வணக்கம் ${entry.customer},\n${what}இன்னும் ${amount} தர வேண்டியுள்ளது. முடியும்போது கொடுங்கள்.\nநன்றி!\n${from}`;
  }
  const what = !sales.length ? ''
    : sales.length === 1 ? ` for your ${items} purchase on ${on(sales[0].date)}`
    : ` for your purchases since ${on(sales[0].date)} (${items})`;
  return `Hello ${entry.customer},\nA gentle reminder that ${amount} is still to be paid${what}. Please pay when you can.\nThank you!\n${from}`;
}

function openReminder(entry, lang = language) {
  reminding = { entry, lang };
  $('remindTitle').textContent = t('remindTitle').replace('{name}', entry.customer);
  $('remindText').value = reminderText(entry, lang);
  document.querySelectorAll('[data-message]').forEach(button =>
    button.setAttribute('aria-pressed', button.dataset.message === lang));
  $('remindShare').hidden = !navigator.share;
  $('remindText').oninput();
  if (!$('remind').open) {
    $('remind').showModal();
    // Phones ring the first button when a window opens, which looks like it is chosen; start on the window instead.
    $('remind').querySelector('form').focus();
  }
}

document.querySelectorAll('[data-message]').forEach(button =>
  button.onclick = () => openReminder(reminding.entry, button.dataset.message));

/** WhatsApp, Share and Copy, for the text box in the window with this name. She picks who gets it. */
function sendButtons(name) {
  const text = $(name + 'Text');
  text.oninput = () => $(name + 'WhatsApp').href = `https://wa.me/?text=${encodeURIComponent(text.value)}`;
  $(name + 'WhatsApp').onclick = () => setTimeout(() => $(name).close(), 0);
  $(name + 'Copy').onclick = async () => {
    try {
      await navigator.clipboard.writeText(text.value);
    } catch {
      text.select();
      document.execCommand('copy');
    }
    $(name).close();
    notice('copied');
  };
  $(name + 'Share').onclick = async () => {
    try {
      await navigator.share({ text: text.value });
      $(name).close();
    } catch (error) {
      if (error.name !== 'AbortError') console.error(error);
    }
  };
}
sendButtons('remind');
sendButtons('offer');

const weekday = date => new Date(date + 'T00:00').toLocaleDateString(language === 'ta' ? 'ta-IN' : 'en-IN', { weekday: 'short' });

const arrow = value => value > 0 ? '▲' : value < 0 ? '▼' : '';

/** A number tile. A change above or below zero is coloured green or red, and its note gets an arrow too. */
function tile(label, value, note, change = 0) {
  const kind = change > 0 ? 'gain' : change < 0 ? 'loss' : '';
  return element('div', { className: kind }, element('span', { textContent: label }),
    element('strong', { textContent: value }),
    note ? element('small', { textContent: kind && !value.startsWith(arrow(change)) ? `${arrow(change)} ${note}` : note }) : '');
}

/** How this week's sales compare with the week before, in words. */
function comparedWithBefore() {
  if (!week.salesBefore) return '';
  const change = Math.round((week.sales - week.salesBefore) / week.salesBefore * 100);
  if (change === 0) return t('sameAsBefore');
  return `${Math.abs(change)}% ${t(change > 0 ? 'moreThanBefore' : 'lessThanBefore')}`;
}

function drawWeek() {
  if (!week) return;
  $('weekDates').textContent = `${day(week.from)} – ${day(week.to)}`;
  $('weekWords').textContent = week.words[language];
  $('weekWords').lang = language;
  // What is being read must match what is shown.
  if (listeningTo?.button === 'week' && listeningTo.key !== weekReading().key) stopListening();
  drawListen();
  const empty = !week.sales && !week.spending && !week.collected && !week.toCollect;
  $('weekEmpty').hidden = !empty;
  $('weekBody').hidden = $('weekListen').hidden = empty;
  if (empty) return;

  const leftOver = week.sales - week.spending;
  $('weekTiles').replaceChildren(
    tile(t('weekSales'), rupees(week.sales), comparedWithBefore(), week.salesBefore ? week.sales - week.salesBefore : 0),
    tile(t('weekSpent'), rupees(week.spending)),
    tile(t(leftOver < 0 ? 'loss' : 'leftOver'), `${arrow(leftOver)} ${rupees(Math.abs(leftOver))}`, t('leftOverHelp'), leftOver),
    tile(t('weekProfit'), `${arrow(week.profit)} ${rupees(week.profit)}`.trim(), t('profitHelp'), week.profit),
    tile(t('weekCollected'), rupees(week.collected), t('owedFrom')),
    tile(t('weekToCollect'), rupees(week.toCollect)));

  // Each day's sales less spending: green above the line with ▲ for a gain, red below with ▼ for a loss.
  // The arrow and the sign carry the meaning too, so colour is never the only clue.
  const nets = week.days.map(d => d.sales - d.spending);
  const up = Math.max(0, ...nets);
  const down = Math.max(0, ...nets.map(net => -net));
  // Room above and below the tallest bars for their arrows and numbers.
  const pad = (up + down) * 0.12 || 1;
  const range = up + down + 2 * pad;
  const best = up > 0 ? nets.indexOf(up) : -1;
  const worst = down > 0 ? nets.indexOf(-down) : -1;
  const baseline = element('span', { className: 'zero-line' });
  baseline.style.top = `${(up + pad) / range * 100}%`;
  $('weekBars').replaceChildren(baseline, ...week.days.map((d, index) => {
    const net = nets[index];
    const kind = net > 0 ? 'gain' : net < 0 ? 'loss' : 'even';
    const tip = element('span', { className: 'tip', hidden: true },
      element('b', { textContent: `${weekday(d.date)} ${day(d.date)}` }),
      `${t('weekSales')} ${rupees(d.sales)}`, element('br'), `${t('weekSpent')} ${rupees(d.spending)}`, element('br'),
      element('strong', { className: kind, textContent: `${arrow(net)} ${t(kind === 'loss' ? 'loss' : 'leftOver')} ${rupees(Math.abs(net))}` }));
    const fill = element('span', { className: `bar-fill ${kind}` });
    const size = Math.abs(net) / range * 100;
    fill.style.height = `${net ? Math.max(size, 1.5) : 0}%`;
    if (net >= 0) fill.style.bottom = `${(down + pad) / range * 100}%`;
    else fill.style.top = `${(up + pad) / range * 100}%`;
    const mark = element('span', { className: `mark ${kind}`,
      textContent: net ? `${arrow(net)}${index === best || index === worst ? ' ' + rupees(Math.abs(net)) : ''}` : '' });
    if (net >= 0) mark.style.bottom = `calc(${(down + pad + net) / range * 100}% + .15rem)`;
    else mark.style.top = `calc(${(up + pad - net) / range * 100}% + .15rem)`;
    const bar = element('button', { type: 'button',
      ariaLabel: `${day(d.date)}: ${t(kind === 'loss' ? 'loss' : 'leftOver')} ${rupees(Math.abs(net))}` }, fill, mark, tip);
    const toggle = shown => { tip.hidden = !shown; };
    bar.onmouseenter = bar.onfocus = () => toggle(true);
    bar.onmouseleave = bar.onblur = () => toggle(false);
    return bar;
  }));
  const labels = element('div', { className: 'days' }, ...week.days.map(d => element('small', { textContent: weekday(d.date) })));
  $('weekBars').nextElementSibling?.classList.contains('days') ? $('weekBars').nextElementSibling.replaceWith(labels)
    : $('weekBars').after(labels);

  $('weekTable').replaceChildren(
    element('thead', {}, element('tr', {}, ...[t('dayCol'), t('weekSales'), t('weekSpent'), t('result')]
      .map(text => element('th', { textContent: text })))),
    element('tbody', {}, ...week.days.map(d => element('tr', {},
      element('td', { textContent: `${weekday(d.date)} ${day(d.date)}` }),
      element('td', { textContent: rupees(d.sales) }), element('td', { textContent: rupees(d.spending) }),
      element('td', { className: d.sales > d.spending ? 'gain' : d.sales < d.spending ? 'loss' : '',
        textContent: `${arrow(d.sales - d.spending)} ${rupees(Math.abs(d.sales - d.spending))}`.trim() })))));

  $('weekBest').replaceChildren(...(week.best.length ? week.best.map(seller => {
    const product = productOf(seller.productId, seller.name);
    return element('li', {},
      pictureFor(seller.productId, seller.name),
      element('div', {}, element('strong', { textContent: product ? productName(product) : seller.name }),
        element('small', { textContent: `${t('sold')} ${seller.quantity}` })),
      element('span', { className: 'money', textContent: rupees(seller.amount) }));
  }) : [element('li', { className: 'empty', textContent: t('noSales') })]));
}

let schemeAnswers = {};
let schemeMatches = null;

/** The 25 trades on the official KKT page, in its own words. */
const trades = [
  ['Bamboo, cane, jute, palm leaf work', 'மூங்கில், பிரம்பு, சணல், பனை ஓலை வேலைப்பாடுகள்'],
  ['Basket, mat, broom or rope making', 'கூடை முடைதல், கயிறு, பாய் பின்னுதல், துடைப்பான் செய்தல்'],
  ['Bead work', 'மணி வேலைப்பாடுகள்'], ['Boat making', 'படகு தயாரித்தல்'], ['Carpentry', 'மரவேலைப்பாடுகள்'],
  ['Doll or toy making (traditional)', 'பொம்மைகள் தயாரித்தல்'], ['Fishnet making', 'மீன் வலை தயாரித்தல்'],
  ['Garland making', 'மலர் வேலைப்பாடுகள்'], ['Glass work', 'கண்ணாடி வேலைப்பாடுகள்'],
  ['Hair and beauty', 'சிகையலங்காரம் மற்றும் அழகுக்கலை'], ['Jewel making', 'நகை தயாரித்தல்'],
  ['Leather crafts and footwear', 'தோல் கைவினைப்பொருட்கள், காலணிகள் தயாரித்தல்'], ['Lock making', 'பூட்டு தயாரித்தல்'],
  ['Masonry', 'கட்டிட வேலைகள்'], ['Metal work', 'உலோக வேலைப்பாடுகள்'],
  ['Musical instrument making (traditional)', 'பாரம்பரிய இசைக்கருவிகள் தயாரித்தல்'],
  ['Painting', 'ஓவியம் வரைதல், வண்ணம் பூசுதல்'], ['Pottery, terracotta', 'மண்பாண்டங்கள், சுடுமண் வேலைகள்'],
  ['Sculpting, stone carving', 'சிற்ப வேலைப்பாடுகள், கற்சிலை வடித்தல்'], ['Stucco work', 'சுதை வேலைப்பாடுகள்'],
  ['Tailoring', 'தையல் வேலை'], ['Traditional textile printing', 'பாரம்பரிய முறையில் ஜவுளி அச்சிடுதல்'],
  ['Tribal harvests and crafts', 'பழங்குடியினரின் இயற்கை சேகரிப்புகள், கைவினைப் பொருட்கள்'],
  ['Washing, ironing, laundry', 'துணி வெளுத்தல், தேய்த்தல்'],
  ['Weaving and embroidery', 'துணி நெய்தல், துணிகளில் கலைவேலைப்பாடுகள்'],
];

const schemeLinks = {
  TWEES: 'https://msmeonline.tn.gov.in/twees/index.php',
  KKT: 'https://msmeonline.tn.gov.in/kkt/index.php',
  MUDRA: 'https://financialservices.gov.in/pradhan-mantri-mudra-yojana-pmmy',
  PMFME: 'https://pmfme.mofpi.gov.in/',
};

function drawSchemes() {
  // An answer that changes makes the old results wrong, so they go.
  const keep = key => event => {
    schemeAnswers[key] = event.target.value;
    schemeMatches = null;
    drawSchemeResults();
  };
  const question = (label, key, options) => {
    const control = select(schemeAnswers[key], t('choose'), options, keep(key));
    control.required = true;
    return field(t(label), control);
  };
  const yesNo = (label, key) => question(label, key, [['true', t('yes')], ['false', t('no')]]);
  $('schemeQuestions').replaceChildren(
    // Each range is sent as its youngest age. The schemes' age limits fall between the ranges, never inside one.
    question('askAge', 'age', [['18', t('age18')], ['36', t('age36')], ['56', t('age56')]]),
    question('askWork', 'work', [['CROCHET', t('workCrochet')], ['FOOD', t('workFood')],
      ...trades.map((names, i) => [`LISTED ${i}`, names[language === 'ta' ? 1 : 0]]), ['OTHER', t('workOther')]]),
    yesNo('askYears', 'fiveYears'),
    yesNo('askRunning', 'running'),
    question('askNeed', 'need', ['UPTO_50K', 'UPTO_3L', 'UPTO_10L', 'OVER_10L'].map(key => [key, t(key)])),
    yesNo('askHome', 'livesInTamilNadu'),
    yesNo('askSubsidy', 'hadSubsidy'));
  drawSchemeResults();
}

function drawSchemeResults() {
  $('schemeResults').replaceChildren(...(!schemeMatches ? [] : [
    ...schemeMatches.map(({ scheme, fit, reasons }) => element('article', { className: 'card scheme' },
      element('img', { src: `scheme-${scheme.toLowerCase()}.svg`, alt: '', width: 160, height: 120 }),
      element('span', { className: `fit ${fit}`, textContent: t(fit) }),
      element('h3', { textContent: t(scheme) }),
      ...(reasons.length ? [element('ul', {}, ...reasons.map(reason => element('li', { textContent: t(reason) })))] : []),
      element('p', { textContent: t(scheme + 'gives') }),
      ...(fit !== 'NO' && scheme !== 'PMFME' ? [element('h4', { textContent: t('takePapers') }),
        element('p', { textContent: t(scheme + 'papers') })] : []),
      ...(fit !== 'NO' && scheme === 'MUDRA' ? [element('button', { type: 'button', className: 'primary', textContent: t('applyStart'), onclick: openApply })] : []),
      element('a', { href: schemeLinks[scheme], target: '_blank', rel: 'noopener', textContent: `${t('officialPage')} ↗` }))),
    element('small', { textContent: t('schemesChecked') })]));
}

$('schemeForm').onsubmit = event => {
  event.preventDefault();
  submit(event.target, async () => {
    const answers = schemeAnswers;
    const is = key => answers[key] === 'true';
    schemeMatches = await api('schemes', { age: Number(answers.age), work: answers.work.split(' ')[0], need: answers.need,
      fiveYears: is('fiveYears'), running: is('running'), livesInTamilNadu: is('livesInTamilNadu'), hadSubsidy: is('hadSubsidy') });
    drawSchemeResults();
    $('schemeResults').focus({ preventScroll: true });
    $('schemeResults').scrollIntoView({ block: 'start' });
  });
};

let summary = null;

async function openLoan() {
  show('loan');
  try {
    await loadLoan();
  } catch (error) {
    failed(error);
  }
}

async function loadLoan() {
  summary = await api(`entries/summary?months=${$('loanMonths').value}`);
  drawLoan();
}

const monthName = (month, lang = language, length = 'long') =>
  new Date(month + '-01T00:00').toLocaleDateString(lang === 'ta' ? 'ta-IN' : 'en-IN', { month: length, year: 'numeric' });

const fullDay = date =>
  new Date(date + 'T00:00').toLocaleDateString(language === 'ta' ? 'ta-IN' : 'en-IN', { day: 'numeric', month: 'short', year: 'numeric' });

function averageNote() {
  const started = summary.firstRecord?.slice(0, 7) ?? '';
  const full = summary.months.filter(month => !month.sofar && month.month >= started).length;
  if (!full) return t('averageNow');
  return full === 1 ? t('averageOne') : t('averageNote').replace('{n}', full);
}

/** Her business month by month, as a plain document for a bank, a self-help group or a loan scheme. */
function drawLoan() {
  if (!summary || !account) return;
  const fact = (label, value) => [element('dt', { textContent: label }), element('dd', { textContent: value })];
  $('loanWho').replaceChildren(
    ...fact(t('business'), account.businessName),
    ...fact(t('owner'), account.name),
    ...fact(t('mobileLabel'), account.mobile),
    ...fact(t('period'), `${fullDay(summary.from)} – ${fullDay(summary.to)}`),
    ...(summary.firstRecord && summary.firstRecord > summary.from ? fact(t('recordsSince'), fullDay(summary.firstRecord)) : []));

  const empty = !summary.total.sales && !summary.total.spending;
  $('loanEmpty').hidden = !empty;
  $('loanBody').hidden = empty;
  if (empty) return;

  const left = summary.average.sales - summary.average.spending;
  $('loanTiles').replaceChildren(
    tile(t('avgSales'), rupees(summary.average.sales)),
    tile(t(left < 0 ? 'loss' : 'avgLeft'), `${arrow(left)} ${rupees(Math.abs(left))}`, '', left),
    tile(t('stockValue'), rupees(summary.stockValue), t('stockNote').replace('{n}', summary.stockCount)),
    tile(t('weekToCollect'), rupees(summary.toCollect)));

  const row = (cell, month, label) => element('tr', {},
    element(cell, { textContent: label }),
    element(cell, { textContent: rupees(month.sales) }),
    element(cell, { textContent: rupees(month.spending) }),
    element(cell, { className: month.sales - month.spending < 0 ? 'loss' : '',
      textContent: `${month.sales - month.spending < 0 ? '−' : ''}${rupees(Math.abs(month.sales - month.spending))}` }),
    element(cell, { textContent: rupees(month.profit) }));
  $('loanTable').replaceChildren(
    element('thead', {}, element('tr', {}, ...['monthCol', 'salesCol', 'spentCol', 'leftCol', 'profitCol']
      .map(key => element('th', { scope: 'col', textContent: t(key) })))),
    element('tbody', {}, ...summary.months.map(month => {
      const line = row('td', month, monthName(month.month, language, 'short'));
      if (month.sofar) line.firstChild.append(element('small', { textContent: t('soFar') }));
      return line;
    })),
    element('tfoot', {}, row('td', summary.total, t('total')), row('td', summary.average, t('average'))));
  $('loanAverageNote').textContent = averageNote();

  $('loanBest').replaceChildren(...(summary.best.length ? summary.best.map(seller => {
    const product = productOf(seller.productId, seller.name);
    return element('li', {},
      element('div', {}, element('strong', { textContent: product ? productName(product) : seller.name }),
        element('small', { textContent: `${t('sold')} ${seller.quantity}` })),
      element('span', { className: 'money', textContent: rupees(seller.amount) }));
  }) : [element('li', { className: 'empty', textContent: t('noSales') })]));
  $('loanShare').hidden = !navigator.share;
}

/** The same summary as plain text, for WhatsApp or an email. */
function loanText() {
  const lines = [`${account.businessName} · ${t('loanTitle')}`, `${t('owner')}: ${account.name} · ${account.mobile}`,
    `${t('period')}: ${fullDay(summary.from)} – ${fullDay(summary.to)}`, ''];
  for (const month of summary.months) {
    lines.push(`${monthName(month.month)}${month.sofar ? ` (${t('soFar')})` : ''}: ${t('salesCol')} ${rupees(month.sales)}, `
      + `${t('spentCol')} ${rupees(month.spending)}, ${t('leftCol')} ${rupees(month.sales - month.spending)}`);
  }
  lines.push('', `${t('average')}: ${t('salesCol')} ${rupees(summary.average.sales)}, `
    + `${t('leftCol')} ${rupees(summary.average.sales - summary.average.spending)}`,
  `${t('stockValue')}: ${rupees(summary.stockValue)}`, `${t('weekToCollect')}: ${rupees(summary.toCollect)}`);
  if (summary.best.length) {
    lines.push('', `${t('bestSellers')}:`, ...summary.best.map(seller => {
      const product = productOf(seller.productId, seller.name);
      return `• ${product ? productName(product) : seller.name}: ${t('sold')} ${seller.quantity}, ${rupees(seller.amount)}`;
    }));
  }
  lines.push('', t('loanHonest'));
  return lines.join('\n');
}

$('loanMonths').onchange = loadLoan;
$('loanPrint').onclick = () => print();
$('loanCopy').onclick = async () => {
  await navigator.clipboard.writeText(loanText());
  notice('copiedSummary');
};
$('loanShare').onclick = async () => {
  try {
    await navigator.share({ title: t('loanTitle'), text: loanText() });
  } catch (error) {
    if (error.name !== 'AbortError') console.error(error);
  }
};

/** Her answers for the loan application. Kept only on this page: never saved, never sent. */
let application = {};

/** The Shishu form's questions. `spoken` ones are long to type, so they have a microphone. The English names are the bank form's own, so they stay in English on paper. */
const applyParts = [
  ['applyLoan', [
    { key: 'amount', bank: 'Loan amount required (Rs.)', type: 'number', min: 1, max: 50000, money: true, required: true },
    { key: 'kind', bank: 'Type of loan', options: { term: 'Term loan', cash: 'Cash credit / overdraft' } },
    { key: 'purpose', bank: 'Purpose of the loan', long: true, hint: true, spoken: true }]],
  ['applyYou', [
    { key: 'name', label: 'owner', bank: 'Name of applicant', required: true },
    { key: 'father', bank: 'Father’s / husband’s name', spoken: true },
    { key: 'born', bank: 'Date of birth', type: 'date' },
    { key: 'sex', bank: 'Sex', options: { female: 'Female', male: 'Male', other: 'Other' } },
    { key: 'study', bank: 'Educational qualification', options: { none: 'None', ten: 'Up to 10th', twelve: '12th', graduate: 'Graduate', professional: 'Professional' } },
    { key: 'home', bank: 'Residential address', long: true, spoken: true },
    { key: 'homeIs', bank: 'Residence', options: { owned: 'Owned', rented: 'Rented' } },
    { key: 'mobile', label: 'mobileLabel', bank: 'Mobile no.', type: 'tel' },
    { key: 'email', bank: 'E-mail', type: 'email' }]],
  ['applyWork', [
    { key: 'business', label: 'business', bank: 'Name of the enterprise' },
    { key: 'owned', bank: 'Constitution', options: { proprietor: 'Proprietor', joint: 'Joint', partners: 'Partnership' } },
    { key: 'place', bank: 'Business address', long: true, spoken: true },
    { key: 'placeIs', bank: 'Business premises', options: { owned: 'Owned', rented: 'Rented' } },
    { key: 'activity', bank: 'Business activity', hint: true, spoken: true },
    { key: 'since', bank: 'In this business since', hint: true },
    { key: 'years', bank: 'Experience (years)', type: 'number', min: 0, max: 80 },
    { key: 'sales', bank: 'Annual sales, existing (Rs.)', type: 'number', min: 0, money: true },
    { key: 'next', bank: 'Annual sales, proposed (Rs.)', type: 'number', min: 0, money: true }]],
  ['applyBank', [
    { key: 'bank', bank: 'Existing account: bank and branch', spoken: true },
    { key: 'loans', bank: 'Existing loans', hint: true, spoken: true }]],
];

const bankTitles = { applyLoan: 'Loan', applyYou: 'Applicant', applyWork: 'Business', applyBank: 'Bank accounts' };

/** Left empty on paper. Some of these are private, and some are the bank's to see in person. */
const applyByHand = [
  ['Bank and branch where the loan is wanted', 'கடன் வேண்டிய வங்கி, கிளை'], ['ID proof and number', 'அடையாளச் சான்று, எண்'],
  ['Address proof and number', 'முகவரிச் சான்று, எண்'], ['Bank account no.', 'வங்கிக் கணக்கு எண்'],
  ['Social category, if asked', 'சமூகப் பிரிவு (கேட்டால்)'], ['Date and place', 'தேதி, இடம்'],
  ['Signature or thumb impression', 'கையெழுத்து அல்லது கைரேகை']];

const applyPapers = [
  ['Proof of identity: voter ID, driving licence, PAN, Aadhaar or passport', 'அடையாளச் சான்று: வாக்காளர் அட்டை, ஓட்டுநர் உரிமம், PAN, ஆதார் அல்லது பாஸ்போர்ட்'],
  ['Proof of address: a phone or electricity bill or property tax receipt from the last 2 months, voter ID, Aadhaar or passport', 'முகவரிச் சான்று: கடந்த 2 மாத தொலைபேசி அல்லது மின் கட்டண ரசீது, சொத்து வரி ரசீது, வாக்காளர் அட்டை, ஆதார் அல்லது பாஸ்போர்ட்'],
  ['2 photos, not older than 6 months', '6 மாதத்துக்குள் எடுத்த 2 புகைப்படங்கள்'],
  ['Price quotations for what you will buy, with the seller’s name', 'வாங்கப் போகும் பொருட்களின் விலைப் பட்டியல், விற்பவர் பெயருடன்'],
  ['Licence or registration of the business, if any', 'தொழில் உரிமம் அல்லது பதிவுச் சான்று (இருந்தால்)'],
  ['Proof of SC, ST, OBC or minority category, if it applies', 'SC, ST, OBC அல்லது சிறுபான்மையினர் சான்று (பொருந்தினால்)']];

async function openApply() {
  notice();
  try {
    const { yearSales } = await api('entries/summary?months=12');
    application = { name: account.name, mobile: account.mobile, business: account.businessName, sales: yearSales, ...application,
      yearSales };
  } catch (error) {
    return failed(error);
  }
  showApplication(false);
  show('apply');
}

/** Either the questions, or the finished page. */
function showApplication(done) {
  $('applyForm').hidden = done;
  $('applyDone').hidden = !done;
  drawApply();
  scrollTo({ top: 0, behavior: 'instant' });
}

function drawApply() {
  $('applyFields').replaceChildren(...applyParts.map(([title, questions]) => element('fieldset', {},
    element('legend', { textContent: t(title) }),
    ...questions.map(({ key, label, type, long, hint, options, bank, money, spoken, ...limits }) => {
      const keep = event => { application[key] = event.target.value; };
      const control = options
        ? select(application[key], t('choose'), Object.keys(options).map(option => [option, t('o_' + option)]), keep)
        : element(long ? 'textarea' : 'input', { ...(type && { type }), ...(long && { rows: 2 }), maxLength: 200, ...limits, id: 'apply-' + key,
          value: application[key] ?? '', placeholder: hint ? t('p_' + key) : '', autocomplete: 'off', oninput: keep });
      const box = field(t(label ?? 'f_' + key), control);
      if (key === 'sales') box.append(element('small', { textContent: t(application.yearSales == null ? 'yearNone' : 'yearNote') }));
      if (!spoken) return box;
      const speak = element('button', { type: 'button', id: 'speak-' + key, className: 'mic', hidden: true, innerHTML: micPicture,
        onclick: () => speakInto(mics.find(mic => mic.button === 'speak-' + key)) });
      // So a screen reader says which question each Speak button is for.
      box.firstChild.id = 'label-' + key;
      speak.setAttribute('aria-describedby', 'label-' + key);
      return element('div', { className: 'spoken' }, box, speak);
    }))));
  drawMic();

  // On paper the bank's English comes first, with Tamil under it when she uses Tamil.
  const row = (bank, own, value) => element('tr', {},
    element('th', { scope: 'row' }, element('span', { lang: 'en', textContent: bank }), ...(language === 'ta' ? [element('small', { textContent: own })] : [])),
    element('td', { textContent: value }));
  const heading = (english, own) => element('h3', {}, english, ...(language === 'ta' ? [element('small', { textContent: ` ${own}` })] : []));
  const written = ({ key, options, money, type }) => {
    const value = application[key];
    if (value == null || String(value).trim() === '') return '';
    if (options) return options[value];
    if (money) return rupees(Number(value));
    return type === 'date' ? value.split('-').reverse().join('/') : String(value);
  };
  $('applySheet').replaceChildren(
    ...applyParts.flatMap(([title, questions]) => [heading(bankTitles[title], t(title)),
      element('table', {}, element('tbody', {}, ...questions.map(question =>
        row(question.bank, t(question.label ?? 'f_' + question.key), written(question)))))]),
    heading('To fill in by hand', 'கையால் எழுத வேண்டியவை'),
    element('table', { className: 'by-hand' }, element('tbody', {}, ...applyByHand.map(([english, tamil]) => row(english, tamil, '')))),
    element('section', { className: 'keep' }, heading('Papers to take', 'எடுத்துச் செல்ல வேண்டிய ஆவணங்கள்'),
      element('ul', { className: 'papers' }, ...applyPapers.map(([english, tamil]) =>
        element('li', {}, english, ...(language === 'ta' ? [element('small', { textContent: tamil })] : []))))),
    element('p', { className: 'honest', lang: 'en', textContent: 'Prepared in Duo Launch from the owner’s answers and records. '
      + 'Yearly sales may be an estimate. Not checked by an accountant or a bank.' }));
  $('applySteps').replaceChildren(...t('applySteps').map(step => element('li', { textContent: step })));
}

$('applyOpen').onclick = openApply;
$('applyBack').onclick = () => $('applyDone').hidden ? openLoan() : showApplication(false);
$('applyChange').onclick = () => showApplication(false);
$('applyPrint').onclick = () => print();
$('applyForm').onsubmit = event => {
  event.preventDefault();
  showApplication(true);
  $('applyPaper').focus({ preventScroll: true });
};

let bill = null;
let billImage = null;

/** Opens the bill for a sale, or the receipt for a payment. They share a page. */
async function openBill(id, kind = 'bill') {
  notice();
  try {
    bill = { kind, ...await api(`entries/${id}/${kind}`) };
  } catch (error) {
    return failed(error);
  }
  drawBill();
  show('bill');
}

/** What the bill or receipt says, in the language on screen, for both the page and the picture. */
function billWords() {
  const named = ({ productId, item }) => {
    const product = productOf(productId, item);
    return product ? productName(product) : item;
  };
  if (bill.kind === 'receipt') {
    return {
      title: t('receipt'), note: t('receiptNote'),
      facts: [[t('receiptNumber'), bill.number], [t('billDate'), fullDay(bill.date)], [t('receiptFrom'), bill.customer]],
      columns: [t('paidForCol'), t('soldOnCol'), t('amountCol')],
      rows: bill.lines.map(line => [soldItem(line), fullDay(line.date), rupees(line.owed)]),
      sums: [[t('received'), rupees(bill.total)], bill.due ? [t('receiptDue'), rupees(bill.due), 'due'] : [t('billAllPaid'), '✓']],
    };
  }
  return {
    title: t('bill'), note: t('billNote'),
    facts: [[t('billNumber'), bill.number], [t('billDate'), fullDay(bill.date)], ...(bill.customer ? [[t('billTo'), bill.customer]] : [])],
    columns: [t('itemCol'), t('quantityCol'), t('priceCol'), t('amountCol')],
    rows: bill.lines.map(line => [named(line),
      [line.quantity, line.unit && (t(line.unit) || line.unit)].filter(part => part != null && part !== '').join(' '),
      rupees(line.amount / line.quantity), rupees(line.amount)]),
    sums: [...bill.returned.map(line => [`${t('billReturned')}: ${soldItem(line)}`, `−${rupees(line.amount)}`]),
      [t('total'), rupees(bill.total)],
      ...(bill.due ? [[t('billPaid'), rupees(bill.paid)], [t('billDue'), rupees(bill.due), 'due']] : [[t('billAllPaid'), '✓']])],
  };
}

function drawBill() {
  if (!bill || !account) return;
  const words = billWords();
  const cells = (tag, row, props = {}) => element('tr', {}, ...row.map(text => element(tag, { ...props, textContent: text })));
  $('billTitle').textContent = words.title;
  $('billNote').textContent = words.note;
  $('billFrom').textContent = account.businessName;
  $('billContact').textContent = `${account.name} · ${account.mobile}`;
  $('billWho').replaceChildren(...words.facts.flatMap(([label, value]) =>
    [element('dt', { textContent: label }), element('dd', { textContent: value })]));
  $('billTable').replaceChildren(
    element('thead', {}, cells('th', words.columns, { scope: 'col' })),
    element('tbody', {}, ...words.rows.map(row => cells('td', row))),
    element('tfoot', {}, ...words.sums.map(([label, amount, className = '']) => element('tr', { className },
      element('td', { colSpan: words.columns.length - 1, textContent: label }), element('td', { textContent: amount })))));
  // Ready before she taps Share: iPhones only open the share sheet straight after a tap.
  prepareBillImage();
}

const letterheadReady = Promise.all([
  new Promise(resolve => {
    const logo = new Image(200, 200);
    logo.onload = () => resolve(logo);
    logo.onerror = () => resolve(null);
    logo.src = 'logo.svg';
  }),
  document.fonts.load('700 48px Comfortaa').catch(() => {})]);

let billDrawing = 0;

async function prepareBillImage() {
  const drawing = ++billDrawing;
  billImage = null;
  const [logo] = await letterheadReady;
  // Another bill or language was chosen meanwhile, or she logged out.
  if (drawing !== billDrawing || !bill || !account) return;
  const picture = document.createElement('canvas');
  paintBill(picture, logo);
  const name = `${bill.kind}-${bill.number}.png`;
  picture.toBlob(blob => {
    if (blob && bill && drawing === billDrawing) billImage = new File([blob], name, { type: 'image/png' });
  }, 'image/png');
}

/** The bill as a picture, always dark on white so it reads well in any chat. */
function paintBill(canvas, logo) {
  const width = 1080, left = 72, right = width - left;
  const context = canvas.getContext('2d');
  const sans = (size, weight = 400) => `${weight} ${size}px system-ui, "Tamil Sangam MN", "Noto Sans Tamil", sans-serif`;
  const serif = size => `600 ${size}px ${getComputedStyle(document.documentElement).getPropertyValue('--serif')}`;
  const ink = '#24163a', muted = '#555', purple = '#5f2a91';
  const words = billWords();

  const paint = () => {
    const text = (words, x, y, font, colour = ink, align = 'left') => {
      Object.assign(context, { font, fillStyle: colour, textAlign: align });
      context.fillText(words, x, y);
    };
    /** Breaks long words and lines to fit, and returns where the last line sits. */
    const wrapped = (words, x, y, room, step, font, colour, align) => {
      context.font = font;
      const fits = line => context.measureText(line).width <= room;
      const lines = [''];
      for (const word of words.split(' ')) {
        const longer = `${lines.at(-1)} ${word}`.trim();
        if (fits(longer)) { lines[lines.length - 1] = longer; continue; }
        if (lines.at(-1)) lines.push('');
        // Whole letters, so a Tamil vowel sign never parts from its letter.
        for (const { segment } of new Intl.Segmenter(language).segment(word)) {
          if (!fits(lines.at(-1) + segment)) lines.push('');
          lines[lines.length - 1] += segment;
        }
      }
      lines.forEach((line, i) => text(line, x, y + i * step, font, colour, align));
      return y + (lines.length - 1) * step;
    };
    const rule = (y, colour = '#ddd', height = 2) => {
      context.fillStyle = colour;
      context.fillRect(left, y, right - left, height);
    };

    // The same letterhead as the loan summary.
    if (logo) context.drawImage(logo, left, 56, 104, 104);
    const nameAt = logo ? left + 130 : left;
    text('Duo Launch', nameAt, 126, '700 50px Comfortaa, system-ui, sans-serif', purple);
    let y = 184;
    rule(y, purple, 5);

    y += 92;
    text(words.title, right, y, sans(44, 600), purple, 'right');
    y = wrapped(account.businessName, left, y, right - left - context.measureText(words.title).width - 48, 64, serif(54));
    y = wrapped(`${account.name} · ${account.mobile}`, left, y + 54, right - left, 44, sans(32), muted);
    rule(y += 34);

    context.font = sans(34);
    const factsAt = left + Math.max(...words.facts.map(([label]) => context.measureText(label).width)) + 36;
    y += 18;
    for (const [label, value] of words.facts) {
      text(label, left, y += 52, sans(34), muted);
      y = wrapped(String(value), factsAt, y, right - factsAt, 46, sans(34));
    }

    // Everything after the first column lines up on the right.
    const ends = [640, 810, right].slice(1 - words.columns.length);
    const others = (row, font) => row.slice(1).forEach((cell, i) => text(cell, ends[i], y, font, ink, 'right'));
    y += 92;
    text(words.columns[0], left, y, sans(34, 600));
    others(words.columns, sans(34, 600));
    rule(y += 26);
    for (const row of words.rows) {
      y += 54;
      others(row, sans(34));
      y = wrapped(row[0], left, y, ends[0] - left - context.measureText(row[1]).width - 30, 46, sans(34));
      rule(y += 26);
    }

    for (const [label, amount, due] of words.sums) {
      if (due) rule(y += 26);
      const size = due ? 44 : 36;
      text(label, left, y += size + 26, sans(size, 600));
      text(amount, right, y, sans(size, 600), ink, 'right');
    }
    text(t('billThanks'), width / 2, y += 110, sans(38, 600), ink, 'center');
    y = wrapped(words.note, width / 2, y + 54, right - left, 40, sans(28), muted, 'center');
    return Math.ceil(y + 72);
  };

  // Once to find how tall it is, then again on a sheet of that height.
  canvas.width = width;
  canvas.height = paint();
  context.fillStyle = '#fff';
  context.fillRect(0, 0, canvas.width, canvas.height);
  if (logo) {
    const size = 520;
    context.globalAlpha = .045;
    context.drawImage(logo, (width - size) / 2, (canvas.height + 190 - size) / 2, size, size);
    context.globalAlpha = 1;
  }
  paint();
}

$('billBack').onclick = () => show('records');
$('billPrint').onclick = () => print();
$('billShare').onclick = async () => {
  if (!billImage) return notice('failed');
  if (navigator.canShare?.({ files: [billImage] })) {
    try {
      await navigator.share({ files: [billImage] });
    } catch (error) {
      if (error.name !== 'AbortError') {
        console.error(error);
        notice('failed');
      }
    }
    return;
  }
  // A browser that can't share pictures saves it instead, for her to attach.
  const link = element('a', { href: URL.createObjectURL(billImage), download: billImage.name });
  link.click();
  setTimeout(() => URL.revokeObjectURL(link.href), 10000);
  notice('billSaved');
};

/** A day as yyyy-mm-dd in her own time zone, offset from today. */
function isoDay(offset) {
  const day = new Date();
  day.setDate(day.getDate() + offset);
  return `${day.getFullYear()}-${String(day.getMonth() + 1).padStart(2, '0')}-${String(day.getDate()).padStart(2, '0')}`;
}

/** Money still to pay with nobody's name would never show in what she has to collect. */
const owesUnnamed = draft => draft.type === 'SALE' && draft.owed > 0 && !draft.customer?.trim();

function isComplete(draft) {
  if (draft.askDay) return false;
  if (draft.saved && draft.type === 'PAYMENT') return draft.amount > 0;
  if (draft.type === 'PAYMENT') return !!draft.customer?.trim() && draft.amount > 0 && draft.amount <= owedBy(draft.customer);
  if (!draft.type || draft.quantity != null && !(draft.quantity > 0)) return false;
  if (draft.type !== 'MADE' && !(draft.amount != null && draft.amount >= 0)) return false;
  if (draft.type === 'SALE' && draft.owed != null && !(draft.owed >= 0 && draft.owed <= draft.amount) || owesUnnamed(draft)) return false;
  return draft.type === 'PURCHASE' ? !!draft.itemName?.trim() : !!draft.productId && draft.quantity > 0;
}

function editProduct(product) {
  editing = product;
  adding = false;
  const form = $('product');
  form.reset();
  forgetPhoto();
  if (product) for (const key of ['name', 'tamilName', 'price', 'cost', 'stock', 'lowAt']) form.elements[key].value = product[key] ?? '';
  drawProductForm();
  if (product) form.elements.name.focus();
}

document.querySelectorAll('nav button').forEach(button => button.onclick = () => { notice(); openPage(button.dataset.view); });

function openPage(view) {
  if (view === 'loan') return openLoan();
  if (view === 'schemes') drawSchemes();
  show(view);
}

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
$('theme').onclick = () => fade(() => {
  const theme = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
  localStorage.setItem('theme', theme);
  setTheme(theme);
});

// Follows the device until she chooses for herself.
matchMedia('(prefers-color-scheme: dark)').addEventListener('change', event => {
  if (!localStorage.getItem('theme')) setTheme(event.matches ? 'dark' : 'light');
});

$('language').onclick = () => fade(() => {
  language = language === 'ta' ? 'en' : 'ta';
  localStorage.setItem('language', language);
  notice();
  translate();
});

$('message').onsubmit = event => {
  event.preventDefault();
  submit(event.target, async () => {
    originalText = $('text').value.trim();
    if (!originalText) return;
    drafts = await api('entries/understand', { text: originalText });
    // An amount that differs from price × quantity, with no discount, came from her, so corrections must not replace it.
    for (const draft of drafts) {
      const product = products.find(candidate => candidate.id === draft.productId);
      draft.amountTyped = draft.amount != null && !draft.discount && !(product && draft.amount === product.price * draft.quantity);
    }
    for (const draft of drafts) draft.askDay = draft.problems.includes('UNKNOWN_DAY');
    drawDrafts();
  });
};

/** Reading aloud: 'idle', 'loading' while the audio comes, or 'playing'. */
let listenState = 'idle';
/** What is being fetched or read. Audio for anything else comes too late and is dropped. */
let listeningTo = null;
/** The last audio and what it says, so hearing it again costs nothing. */
let heard = null;
const player = new Audio();
player.onended = () => { if (listenState === 'playing') stopListening(); };

/** A moment of silence. Playing it during her tap lets iPhones play the real audio once it arrives. */
const SILENCE = 'data:audio/wav;base64,' + btoa('RIFF\x44\x03\0\0WAVEfmt \x10\0\0\0\x01\0\x01\0\x40\x1f\0\0\x40\x1f\0\0\x01\0\x08\0data\x20\x03\0\0'
  + '\x80'.repeat(800));

/** The phone's own voice for her language, if it has one. Used when Sarvam can't be. */
const phoneVoice = () => window.speechSynthesis?.getVoices().find(voice => voice.lang.toLowerCase().startsWith(language));
if (window.speechSynthesis) speechSynthesis.onvoiceschanged = drawListen;

/**
 * Something to read aloud. `key` changes with the words, `button` says which button started it, `fetch` gets
 * Sarvam's audio, and `phone` is the words for the phone's own voice.
 */
const weekReading = () => ({ key: `week ${week.words[language]}`, button: 'week',
  fetch: () => api(`voice/week?language=${language}`, undefined, 'POST'),
  phone: language === 'ta' ? week.words.taAloud : week.words.en });

function drawListen() {
  const draw = (button, name, idle) => {
    const state = listeningTo?.button === name ? listenState : 'idle';
    button.hidden = !voiceReady && !phoneVoice();
    button.classList.toggle('recording', state === 'playing');
    button.querySelector('span').textContent = t({ idle, loading: 'gettingVoice', playing: 'stop' }[state]);
  };
  draw($('listen'), 'week', 'listen');
  // With no voice to listen to, the words are all there is.
  const alone = $('listen').hidden;
  if (alone !== $('weekRead').classList.contains('alone')) {
    $('weekRead').classList.toggle('alone', alone);
    $('weekRead').open = alone;
  }
  document.querySelectorAll('[data-listen]').forEach(button => draw(button, button.dataset.listen, 'readAloud'));
}

function stopListening() {
  if (listenState === 'idle') return;
  listenState = 'idle';
  listeningTo = null;
  player.pause();
  window.speechSynthesis?.cancel();
  drawListen();
}

function unlockPlayer() {
  player.src = SILENCE;
  player.play().catch(() => {});
}

function speakWithPhone(reading) {
  const voice = phoneVoice();
  if (!voice) return false;
  // The moment of silence would otherwise end now, and stop this voice as if it had finished.
  player.pause();
  const speech = Object.assign(new SpeechSynthesisUtterance(reading.phone), { voice, lang: voice.lang });
  let started = false;
  speech.onstart = () => { started = true; };
  speech.onend = speech.onerror = event => {
    if (listeningTo !== reading) return;
    stopListening();
    // Some browsers list voices they can't use, and end without having said anything.
    if ((event.type === 'error' || !started) && !reading.unasked) notice('listenFailed');
  };
  speechSynthesis.speak(speech);
  return true;
}

/** `unasked` readings start by themselves, so nothing is said when they can't. */
async function listenTo(reading) {
  stopListening();
  listeningTo = reading;
  listenState = 'loading';
  drawListen();
  try {
    if (voiceReady && heard?.key !== reading.key) {
      if (!reading.unasked) unlockPlayer();
      const audio = await reading.fetch();
      if (listeningTo !== reading) return;
      if (heard) URL.revokeObjectURL(heard.url);
      heard = { key: reading.key, url: URL.createObjectURL(audio) };
    }
    if (heard?.key === reading.key) {
      player.src = heard.url;
      await player.play();
    } else if (!speakWithPhone(reading)) throw new Error('No voice');
  } catch (error) {
    if (listeningTo !== reading) return;
    console.error(error);
    if (error.status === 401) {
      signedOut();
      goToAccess(false);
      return notice('logInAgain');
    }
    // When the browser only refused to start by itself, the audio is here and her tap will play it.
    if (error.name === 'NotAllowedError' && reading.unasked || !speakWithPhone(reading)) {
      stopListening();
      return reading.unasked || notice('listenFailed');
    }
  }
  if (listeningTo !== reading) return;
  listenState = 'playing';
  drawListen();
}

$('listen').onclick = () => {
  if (listeningTo?.button === 'week') return stopListening();
  notice();
  listenTo(weekReading());
};

const micPicture = '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="9" y="3" width="6" height="11" rx="3"/><path d="M5 11a7 7 0 0 0 14 0M12 18v3"/></svg><i class="bars"><b></b><b></b><b></b><b></b><b></b></i><span></span>';

/** The microphones: one fills the box for a new record, one asks a question straight away, the rest are on the loan application. */
const mics = [
  { button: 'mic', form: 'message', use(text) {
    // She can read and correct the words before tapping Next.
    const box = $('text');
    box.value = [box.value.trim(), text].filter(Boolean).join(' ').slice(0, 1000);
    box.focus();
  } },
  { button: 'askMic', form: 'askForm', use: text => ask(text.slice(0, 300), true) },
  ...applyParts.flatMap(([, questions]) => questions).filter(question => question.spoken).map(({ key }) => ({
    button: 'speak-' + key, form: 'applyForm', use(text) {
      // The full stop at the end belongs to a sentence, not to a name or an address.
      application[key] = [application[key]?.trim(), text.trim().replace(/[.।]$/, '')].filter(Boolean).join(' ').slice(0, 200);
      const box = $('apply-' + key);
      if (!box) return;
      box.value = application[key];
      box.focus();
    }
  }))
];
/** The one she is speaking into. */
let speakingTo = null;

/** The microphone shows how long she has spoken, and becomes Stop while she does. */
function drawMic() {
  const seconds = Math.floor((Date.now() - recordingStarted) / 1000);
  $('orType').hidden = !voiceReady;
  for (const mic of mics) {
    const button = $(mic.button);
    // The loan application's are there only once she has opened it.
    if (!button) continue;
    const state = mic === speakingTo ? voiceState : 'idle';
    button.hidden = !voiceReady;
    button.dataset.state = state;
    button.classList.toggle('recording', state === 'recording');
    button.setAttribute('aria-pressed', state === 'recording');
    button.disabled = voiceState !== 'idle' && state !== 'recording';
    $(mic.form).querySelector('.primary').disabled = voiceState !== 'idle';
    button.lastElementChild.textContent = state === 'recording'
      ? `${t('stop')} ${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`
      : t(state === 'writing' ? 'writing' : 'speak');
  }
}

/** `keep` sends what she said. Logging out throws it away. */
function stopRecording(keep) {
  if (!recorder) return;
  recorder.keep = keep;
  recorder.stop();
}

// The loan application's get this when they are drawn.
for (const mic of mics) if ($(mic.button)) $(mic.button).onclick = () => speakInto(mic);

async function speakInto(mic) {
  // Her voice shouldn't be recorded over the app's own. A question's answer is read aloud without another tap.
  stopListening();
  if (mic.form === 'askForm') unlockPlayer();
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
  speakingTo = mic;
  const chunks = [];
  const loudest = listenForSpeech(stream, moveBars(mic));
  const thisRecorder = recorder = new MediaRecorder(stream);
  thisRecorder.ondataavailable = event => event.data.size && chunks.push(event.data);
  thisRecorder.onstop = () => {
    stream.getTracks().forEach(track => track.stop());
    clearInterval(recordingTimer);
    recorder = null;
    voiceState = 'idle';
    drawMic();
    const spoke = loudest.stop() >= SPEECH_LEVEL;
    if (!thisRecorder.keep) return;
    if (!spoke || !chunks.length) return notice('voiceSilent');
    // Chrome records WebM, Safari MP4: the server accepts both.
    sendVoice(new Blob(chunks, { type: thisRecorder.mimeType || chunks[0].type }), mic);
  };
  thisRecorder.start();
  recordingStarted = Date.now();
  voiceState = 'recording';
  recordingTimer = setInterval(() => {
    if (Date.now() - recordingStarted >= MAX_SECONDS * 1000) stopRecording(true);
    else drawMic();
  }, 250);
  drawMic();
}

/** Sound bars that follow her voice, on microphones that have them: the newest sound on the right, older ones moving left. */
function moveBars(mic) {
  const sounds = [0, 0, 0, 0, 0];
  let peak = .04;
  return loudness => {
    sounds.shift();
    // Measured against her own loudest, so the bars move as much for a quiet voice as for a loud one.
    peak = Math.max(loudness, peak * .99, .04);
    sounds.push((loudness / peak) ** 1.6);
    $(mic.button)?.querySelectorAll('.bars b').forEach((bar, i) => bar.style.setProperty('--sound', sounds[i].toFixed(2)));
  };
}

/** Keeps the loudest moment of the recording. `stop()` returns it, from 0 for silence to about 1. */
function listenForSpeech(stream, hear) {
  const context = new AudioContext();
  const analyser = context.createAnalyser();
  context.createMediaStreamSource(stream).connect(analyser);
  const samples = new Float32Array(analyser.fftSize);
  let loudest = 0;
  const timer = setInterval(() => {
    analyser.getFloatTimeDomainData(samples);
    const loudness = Math.sqrt(samples.reduce((sum, sample) => sum + sample * sample, 0) / samples.length);
    loudest = Math.max(loudest, loudness);
    hear(loudness);
  }, 80);
  return { stop() { clearInterval(timer); context.close(); return loudest; } };
}

async function sendVoice(audio, mic) {
  voiceState = 'writing';
  drawMic();
  const form = new FormData();
  form.append('audio', audio, 'voice');
  await submit($(mic.form), async () => {
    const { text } = await api('voice', form);
    // If she logged out meanwhile, the words are dropped.
    if (speakingTo === mic) await mic.use(text);
  }, { 413: 'voiceUnclear', 415: 'voiceUnclear', 422: 'voiceUnclear', 503: 'voiceOff' });
  voiceState = 'idle';
  drawMic();
}

/** Questions and answers, kept only on this page until she logs out. */
let chat = [];

const speaker = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 9.5v5h3.5L12 18V6L7.5 9.5zM15.5 9a4.5 4.5 0 0 1 0 6M18 6.5a8 8 0 0 1 0 11"/></svg><span></span>';

function drawChat() {
  // Keeps the Tamil ending on the same line as its amount.
  const said = answer => answer[language].replaceAll('-க்கு', '-\u2060க்கு');
  $('chat').replaceChildren(
    element('p', { className: 'bubble', textContent: t('askHello') }),
    ...chat.flatMap(({ id, question, answer, failed }) => {
      const reply = element('div', { className: 'bubble' });
      if (!answer) reply.append(element('p', { textContent: t(failed ? 'askFailed' : 'askLooking') }));
      else {
        const listen = element('button', { type: 'button', className: 'mic', innerHTML: speaker, onclick: () => {
          if (listeningTo?.button === String(id)) return stopListening();
          notice();
          listenTo(answerReading(id, answer));
        } });
        listen.dataset.listen = id;
        reply.append(element('p', { textContent: said(answer) }),
          ...(answer.ai && answer.topic !== 'OTHER' ? [element('small', { textContent: t('askAi') })] : []),
          element('div', { className: 'actions' }, listen,
            ...(answer.go ? [element('button', { type: 'button', textContent: t('goPage')[answer.go], onclick: () => openFrom(question, answer) })] : [])));
      }
      return [element('p', { className: 'bubble hers', textContent: question }), reply];
    }));
  // Before her first question they are all in view. After it they are one line to swipe, so the answer has room.
  $('ideas').classList.toggle('row', chat.length > 0);
  $('ideas').replaceChildren(
    ...t('askIdeas').map(idea => element('button', { type: 'button', textContent: idea, onclick: () => ask(idea) })),
    element('button', { type: 'button', textContent: t('goPage').offer, onclick: () => openOffer() }));
  drawListen();
}

const answerReading = (id, { topic, period, productId, customer, enAloud, taAloud }) => ({
  key: `answer ${id} ${language}`, button: String(id), phone: language === 'ta' ? taAloud : enAloud,
  fetch: () => api('ask/aloud', { topic, period, productId, customer, language })
});

/** The page that helps with an answer. */
function openFrom(question, { topic, go, productId, occasion }) {
  notice();
  if (!matchMedia('(min-width: 56rem)').matches && go !== 'offer') closeAsk();
  if (go === 'offer') return openOffer(productId, occasion);
  openPage(go);
  if (topic === 'RECORD') {
    $('text').value = question;
    $('text').focus();
  }
}

/** Her last question at the top of the chat, with the answer below it. */
function showLatest() {
  const last = [...$('chat').querySelectorAll('.hers')].at(-1);
  if (last) $('askScroll').scrollTop += last.getBoundingClientRect().top - $('askScroll').getBoundingClientRect().top - 12;
}

function openAsk() {
  notice();
  openMenu();
  floatArea(); // notes her size before she is hidden
  $('ask').hidden = false;
  $('askOpen').hidden = true;
  placeAsk();
  $('askOpen').setAttribute('aria-expanded', true);
  tipFollowed(2);
  // Not the box, or a phone's keyboard would cover the chat.
  $('ask').focus({ preventScroll: true });
  showLatest();
}

/** What was asked stays until she logs out. */
function closeAsk() {
  if ($('ask').hidden) return;
  // The week's own reading goes on.
  if (listeningTo && listeningTo.button !== 'week') stopListening();
  if (speakingTo?.form === 'askForm') stopRecording(false);
  $('ask').hidden = true;
  $('askOpen').hidden = false;
  $('askOpen').setAttribute('aria-expanded', false);
  placeAsk();
}

let askSize = { width: 0, height: 0 };

/** Where the helper may float: anywhere on the page, but not over the top bar or the menu. */
function floatArea() {
  // She has no size while the chat is open in her place.
  if (!$('askOpen').hidden) askSize = $('askOpen').getBoundingClientRect();
  const button = askSize;
  const side = document.querySelector('.side').getBoundingClientRect();
  const wide = matchMedia('(min-width: 56rem)').matches;
  const left = (wide ? side.right : 0) + 8;
  const top = (wide ? 0 : side.bottom) + 8;
  const bottom = wide ? innerHeight : document.querySelector('nav').getBoundingClientRect().top;
  return {
    left, top,
    width: Math.max(1, document.documentElement.clientWidth - 8 - button.width - left),
    height: Math.max(1, bottom - 8 - button.height - top)
  };
}

const within = part => Math.min(1, Math.max(0, part));
// Kept on this device as parts of the page, so she stays in view on a turned phone or a smaller window.
let askAt = null;
try {
  const saved = JSON.parse(localStorage.getItem('askAt'));
  if (Number.isFinite(saved?.x) && Number.isFinite(saved?.y)) askAt = { x: within(saved.x), y: within(saved.y) };
} catch { /* she starts in the corner */ }

function placeAsk() {
  if (!askAt) return;
  const area = floatArea();
  const left = area.left + askAt.x * area.width;
  const top = area.top + askAt.y * area.height;
  Object.assign($('askOpen').style, { left: `${left}px`, top: `${top}px`, right: 'auto', bottom: 'auto' });
  placeChat(area, left, top);
}

/** On a wide screen the chat opens from the side and height she was left at. On a phone it needs the whole width. */
function placeChat(area, left, top) {
  if ($('ask').hidden) return;
  if (!matchMedia('(min-width: 56rem)').matches) return $('ask').removeAttribute('style');
  const { offsetWidth: width, offsetHeight: height } = $('ask');
  const x = askAt.x < .5 ? left : left + askSize.width - width;
  const y = askAt.y < .5 ? top : top + askSize.height - height;
  const clamp = (value, least, most) => Math.max(least, Math.min(value, most));
  Object.assign($('ask').style, {
    left: `${clamp(x, area.left, document.documentElement.clientWidth - 8 - width)}px`,
    // Below the light, language and bell buttons.
    top: `${clamp(y, 72, innerHeight - 8 - height)}px`,
    right: 'auto',
    bottom: 'auto'
  });
}

let drag = null;
let dragged = false;
$('askOpen').onpointerdown = event => {
  dragged = false;
  if (!event.isPrimary || event.button) return;
  const button = $('askOpen').getBoundingClientRect();
  drag = { x: event.clientX, y: event.clientY, left: button.left, top: button.top };
  $('askOpen').setPointerCapture(event.pointerId);
};
$('askOpen').onpointermove = event => {
  if (!drag || !event.isPrimary) return;
  const x = event.clientX - drag.x;
  const y = event.clientY - drag.y;
  // A finger is never quite still when it taps.
  if (!dragged && Math.hypot(x, y) < 8) return;
  dragged = true;
  $('askOpen').classList.add('dragging');
  const area = floatArea();
  askAt = { x: within((drag.left + x - area.left) / area.width), y: within((drag.top + y - area.top) / area.height) };
  placeAsk();
};
$('askOpen').onpointerup = $('askOpen').onpointercancel = () => {
  drag = null;
  $('askOpen').classList.remove('dragging');
  if (dragged) try { localStorage.setItem('askAt', JSON.stringify(askAt)); } catch { /* private window */ }
};
addEventListener('resize', placeAsk);
// Her label is wider in Tamil, and the menu can be folded.
const askSizes = new ResizeObserver(placeAsk);
askSizes.observe($('askOpen'));
askSizes.observe(document.querySelector('.side'));

$('askOpen').onclick = event => {
  // Letting go after a drag counts as a click too. A click from the keyboard has no detail.
  if (dragged && event.detail) return;
  openAsk();
};
$('askClose').onclick = () => { closeAsk(); $('askOpen').focus(); };
$('ask').onkeydown = event => { if (event.key === 'Escape') $('askClose').click(); };

/** When she spoke the question, the answer is read aloud too. */
async function ask(text, spoken = false) {
  if (chat.at(-1) && !chat.at(-1).answer && !chat.at(-1).failed) return;
  stopListening();
  notice();
  const asked = { id: (chat.at(-1)?.id ?? 0) + 1, question: text };
  chat.push(asked);
  $('question').value = '';
  drawChat();
  showLatest();
  try {
    asked.answer = await api('ask', { text });
  } catch (error) {
    console.error(error);
    asked.failed = true;
    if (error.status === 401 && account) {
      signedOut();
      goToAccess(false);
      return notice('logInAgain');
    }
  }
  // She may have logged out while it was on its way.
  if (!chat.includes(asked)) return;
  drawChat();
  showLatest();
  if (spoken && asked.answer && !$('ask').hidden) {
    listenTo({ ...answerReading(asked.id, asked.answer), unasked: true });
  }
}

$('askForm').onsubmit = event => {
  event.preventDefault();
  const text = $('question').value.trim();
  if (text) ask(text);
};

/** The message last written for her customers, and what it says about the price. */
let offerDraft = null;
let offerLanguage = 'ta';

function openOffer(productId, occasion) {
  notice();
  offerDraft = null;
  offerLanguage = language;
  drawOffer();
  const form = $('offerForm').elements;
  form.product.value = productId ?? '';
  form.occasion.value = occasion ?? '';
  form.offerPrice.value = '';
  drawOffer();
  $('offer').showModal();
  $('offerForm').focus();
}

function drawOffer() {
  const { product, occasion } = $('offerForm').elements;
  const fill = (list, first, options) => {
    const chosen = list.value;
    list.replaceChildren(element('option', { value: '', textContent: first }),
      ...options.map(([value, textContent]) => element('option', { value, textContent })));
    list.value = chosen;
    if (list.selectedIndex < 0) list.value = '';
  };
  fill(product, t('offerGreeting'), products.map(one => [one.id, `${productName(one)} · ${rupees(one.price)}`]));
  fill(occasion, t('offerNoOccasion'), Object.entries(t('occasions')));
  $('offerPriceField').hidden = !product.value;
  document.querySelectorAll('[data-offer]').forEach(button =>
    button.setAttribute('aria-pressed', button.dataset.offer === offerLanguage));
  $('offerWrite').textContent = t(offerDraft ? 'offerAgain' : 'offerWrite');
  $('offerResult').hidden = !offerDraft;
  $('offerShare').hidden = !navigator.share;
  if (!offerDraft) return;
  const { price, ai } = offerDraft;
  $('offerNote').textContent = t(ai ? 'offerAi' : 'offerPlain');
  const warning = price?.level === 'LOSS' ? price.loss > 0 ? t('offerLoss')(rupees(price.loss)) : t('offerNothing')
    : price?.level === 'THIN' ? t('offerThin')(rupees(price.keeps)) : '';
  $('offerWarning').hidden = !warning;
  $('offerWarning').textContent = warning;
}

$('offerForm').elements.product.onchange = drawOffer;
$('offerClose').onclick = () => $('offer').close();
document.querySelectorAll('[data-offer]').forEach(button => button.onclick = () => {
  offerLanguage = button.dataset.offer;
  drawOffer();
});
$('offerForm').onsubmit = event => {
  event.preventDefault();
  const { product, occasion, offerPrice } = event.target.elements;
  if (!product.value && !occasion.value) return notice('offerChoose');
  $('offerWrite').textContent = t('offerWriting');
  submit(event.target, async () => {
    offerDraft = await api('ask/message', { productId: product.value ? Number(product.value) : null,
      occasion: occasion.value || null, offerPrice: product.value && offerPrice.value ? Number(offerPrice.value) : null,
      language: offerLanguage });
    $('offerText').value = offerDraft.text;
    $('offerText').lang = offerLanguage;
    $('offerText').oninput();
  }, { 422: 'offerTooHigh', 400: 'offerTooHigh' }).then(() => {
    drawOffer();
    if (offerDraft) $('offerResult').scrollIntoView({ block: 'nearest' });
  });
};

/** Just what the server needs from a line, without boxes that don't belong to its kind. */
const toLine = ({ type, productId, itemName, quantity, unit, amount, customer, owed, entryDate, restocked }) => ({
  type, unit,
  itemName: type === 'PAYMENT' ? null : itemName,
  quantity: type === 'PAYMENT' ? null : quantity,
  productId: type === 'PURCHASE' || type === 'PAYMENT' ? null : productId,
  amount: type === 'MADE' ? null : amount,
  customer: ['SALE', 'PAYMENT', 'RETURN'].includes(type) ? customer?.trim() || null : null,
  restocked: type === 'RETURN' ? restocked !== false : null,
  owed: type === 'SALE' && owed > 0 ? owed : null,
  entryDate: entryDate || null
});

$('check').onsubmit = event => {
  event.preventDefault();
  if (!drafts.every(isComplete)) {
    drawDrafts();
    const badPayment = drafts.some(draft => draft.type === 'PAYMENT' && draft.customer?.trim() && draft.amount > 0
      && !isComplete(draft));
    notice(badPayment ? 'checkPayment' : drafts.some(owesUnnamed) ? 'whoOwes' : 'fillIn');
    return;
  }
  submit(event.target, async () => {
    const lines = drafts.map(toLine);
    await api('entries', { originalText, lines });
    drafts = [];
    $('text').value = '';
    drawDrafts();
    const before = products;
    // A filter could hide what she has just saved.
    if (filterCount()) clearFilter();
    await refresh();
    notice('saved');
    lowAlerts(justRanLow(before));
    tipFollowed(1);
  });
};

$('notice').onclick = hideNotice;
$('goSignUp').onclick = $('heroSignUp').onclick = $('closingSignUp').onclick = () => goToAccess(true);
$('goLogIn').onclick = $('heroLogIn').onclick = () => goToAccess(false);
// The next part of the page. On a wide screen the steps are already in view, so that is the cards.
$('seeMore').onclick = () => {
  const steps = document.querySelector('.how');
  (steps.getClientRects().length ? steps : $('more')).scrollIntoView();
};
$('leaveAccess').onclick = () => history.state?.entering ? history.back() : drawFront(false);
addEventListener('popstate', event => {
  if (document.body.dataset.view !== 'welcome') return;
  notice();
  $('access').reset();
  signingUp = resetting = false;
  drawAccess();
  drawFront(Boolean(event.state?.entering));
});

/** Moves between logging in, signing up and choosing a new PIN. The card grows or shrinks to fit instead of jumping. */
function switchAccess(asNew, forgot = false) {
  if (asNew === signingUp && forgot === resetting) return;
  const card = $('access');
  const before = card.offsetHeight;
  signingUp = asNew;
  resetting = forgot;
  card.elements.pin.value = card.elements.code.value = '';
  notice();
  drawAccess();
  if (calm()) return;
  // A quick second tap starts from wherever the first had got to.
  card.getAnimations().forEach(running => running.cancel());
  card.animate([{ height: before + 'px', overflow: 'clip' }, { height: card.offsetHeight + 'px', overflow: 'clip' }],
    { duration: 280, easing: 'cubic-bezier(.2, .7, .2, 1)' });
}

$('tabLogIn').onclick = $('rememberPin').onclick = () => switchAccess(false);
$('tabSignUp').onclick = () => switchAccess(true);

$('forgotPin').onclick = () => {
  switchAccess(false, true);
  $('access').elements[localStorage.getItem('mobile') ? 'code' : 'mobile'].focus();
};

/** Forgets the number kept on this device, so someone else can log in. */
$('otherMobile').onclick = () => {
  localStorage.removeItem('mobile');
  $('access').elements.pin.value = '';
  notice();
  drawAccess();
  $('access').elements.mobile.focus();
};

$('access').onsubmit = event => {
  event.preventDefault();
  const form = event.target;
  const details = Object.fromEntries(new FormData(form));
  if (!/^(\+?91|0)?[6-9][0-9]{9}$/.test(details.mobile.replace(/[\s()-]/g, ''))) return notice('badMobile');
  if (resetting && details.code.replace(/\D/g, '').length !== 12) return notice('badCode');
  if (!isPin(details.pin)) return notice('badPin');
  submit(form, async () => {
    const owner = resetting
      ? await api('account/reset', { mobile: details.mobile, code: details.code, newPin: details.pin })
      : await api(signingUp ? 'account/signup' : 'account/login', details);
    resetting = false;
    form.reset();
    // Before anything else can fail: this is the only time she sees it.
    if (owner.recoveryCode) showNewCode(owner.recoveryCode);
    const isNewOwner = signingUp;
    await signedIn(owner);
    if (isNewOwner) goToTip(0);
    lowAlerts(lowProducts().filter(isNew));
  }, { 400: 'weakPin', 401: resetting ? 'wrongCode' : 'wrongLogin', 409: 'mobileTaken', 429: resetting ? 'lockedCode' : 'locked' });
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

$('recovery').onsubmit = event => {
  event.preventDefault();
  const form = event.target;
  const { pin } = Object.fromEntries(new FormData(form));
  if (!isPin(pin)) return notice('badPin');
  submit(form, async () => {
    const { recoveryCode, ...kept } = await api('account/recovery-code', { pin });
    account = kept;
    form.reset();
    drawRecovery();
    showNewCode(recoveryCode);
  }, { 422: 'wrongPin', 429: 'locked' });
};

$('meButton').onclick = () => openMenu($('meMenu').hidden && 'me');
$('bellButton').onclick = () => {
  // The pop-ups would cover the list they are about.
  notice();
  openMenu($('bellMenu').hidden && 'bell');
};
$('goProfile').onclick = () => { notice(); show('profile'); };
$('bellRead').onclick = () => markSeen(false);
$('bellClear').onclick = () => markSeen(true);
// A tap anywhere else, or Escape, closes them.
document.addEventListener('click', event => { if (!event.target.closest('#me, #bell')) openMenu(); });
document.addEventListener('keydown', event => {
  const open = ['me', 'bell'].find(menu => !$(menu + 'Menu').hidden);
  if (event.key !== 'Escape' || !open) return;
  openMenu();
  $(open + 'Button').focus();
});

// Logging out clears anything she hasn't saved, so ask first.
$('logout').onclick = () => {
  openMenu();
  $('leave').showModal();
  $('leave').querySelector('form').focus();
};
$('leave').querySelector('form').onsubmit = event => {
  if (event.submitter?.value !== 'leave') return;
  submit(document.querySelector('.side'), async () => {
    await api('account/logout', null, 'POST');
    signedOut();
  });
};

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
    // If the photo can't be opened she is told, and nothing is saved yet.
    if (!await photoReady) return;
    const product = Object.fromEntries(new FormData(event.target));
    for (const key of ['price', 'cost', 'stock']) product[key] = Number(product[key]);
    product.lowAt = product.lowAt === '' ? null : Number(product.lowAt);
    await savePhoto(await (editing ? api('products/' + editing.id, product, 'PUT') : api('products', product)));
    editProduct(null);
    await refresh();
    tipFollowed(0);
    notice('saved');
  }, { 409: 'duplicate', photo: 'photoFailed' });
};

translate();
api('account').then(signedIn).catch(error => {
  signedOut();
  if (error.status !== 401) {
    failed(error);
  }
});
