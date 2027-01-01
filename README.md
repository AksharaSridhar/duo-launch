<p align="center">
<img src="docs/images/banner.png" width="100%" alt="Duo Launch: a business partner she can talk to, in Tamil and English">
</p>

<p align="center">
<a href="#what-it-looks-like">Screenshots</a> ·
<a href="#what-it-does">Features</a> ·
<a href="#how-it-works">How it works</a> ·
<a href="#run-it">Run it</a> ·
<a href="#demo-account">Demo account</a> ·
<a href="#accounts-and-privacy">Privacy</a> ·
<a href="#more-about-each-part">Details</a>
</p>

Duo Launch is a voice-first business assistant for women who run small businesses. She says what happened in Tamil, English or both, and it becomes sales records, advice and loan paperwork.

Built by **Akshara Sridhar** and **Indumathi Ravichandran** for the GHCI 27 Hackathon, Problem Statement 1: Founder's Edge.

> **AI helps. Java counts. She decides.** AI understands what she says and drafts messages. Java works out every amount. No record is saved until she confirms it.

## What it looks like

<p align="center">
<img src="docs/images/check.png" width="32%" alt="Speak a sale. A sale of two crochet bags to Sumathi for ₹900, all still to pay, waiting to be saved">
<img src="docs/images/chat.png" width="32%" alt="Ask the chatbot. The chatbot says 4 customers still have to pay ₹1,700, and names them">
<img src="docs/images/week.png" width="32%" alt="See the week. This week: sales ₹5,396, spent ₹2,120, profit ₹3,496, still to collect ₹1,700">
<img src="docs/images/offer.png" width="32%" alt="Message customers. A Pongal offer for the crochet bag at ₹400, with WhatsApp, Share and Copy buttons">
<img src="docs/images/products.png" width="32%" alt="Price and stock. The Products page suggests ₹290 for the coaster set and shows which products are running low">
<img src="docs/images/bill.png" width="32%" alt="Bills and receipts. A bill to Kavita for three key chains, ₹216, paid in full">
<img src="docs/images/schemes.png" width="32%" alt="Government schemes. The scheme finder says Mudra is worth applying for and KKT is not a match now">
<img src="docs/images/bank.png" width="32%" alt="Bank summary. A business summary with average monthly sales of ₹8,900">
<img src="docs/images/dark.png" width="32%" alt="Light or dark. The Records page in dark mode, with sales today of ₹1,436">
</p>

Every screen works in Tamil and English, in light and dark mode, and on a phone or a computer. The screenshots show the demo account, with made-up customers and figures.

## What it does

| Area | What she can do |
|---|---|
| **Record** | Sales, purchases, things made, payments, credit, returns and discounts, by voice or typing. Two customers can be in one sentence. Any record can be found with filters, then corrected or deleted. |
| **Products** | Photo, selling price, cost and stock for each one. A notification when stock runs low, and advice when a price earns too little. |
| **Understand** | Today's sales and spending, a seven-day chart with profit and best sellers, a summary read aloud, and a chatbot that answers by voice or text. |
| **Customers** | Who still owes money, payment reminders, bills, receipts, and offer or festival messages drafted by AI, to send on WhatsApp. |
| **Grow** | Government schemes that may fit, with the reasons and the papers to take. A business summary for a bank, and a draft Mudra (Shishu) loan application. |
| **Account** | Mobile number and 6-digit PIN, with a recovery code for a forgotten PIN. |

### Find a record

<p align="center">
<img src="docs/images/filter.png" width="32%" alt="Find any record. The filters are set to Sold, Last month and Devi, and show her two crochet bag sales, ₹1,350 and ₹900">
<img src="docs/images/filter-tamil.png" width="32%" alt="The same in Tamil. The same filters and the same two sales, in Tamil and in dark mode">
</p>

On the Records page, **Filter** opens these choices above the list. They can be combined, such as what Devi bought last month.

| Filter | Choices |
|---|---|
| **What happened** | Sold, bought, made, returned or got paid |
| **When** | Today, the last 7 days, this month, last month, or dates she chooses |
| **Product** | Any of her products |
| **Customer** | Anyone named in her records. "Devi" and "தேவி" are found together. |

The filters search all her records, not just the ones on the page. The button shows how many are on, and **Clear filters** brings back the full list. Saving a new record clears them too, so she always sees it.

## How it works

<p align="center">
<img src="docs/images/architecture.png" width="100%" alt="The eight steps, in the order listed below">
</p>

1. **She speaks**, or types, on her phone or computer.
2. **Speech to text:** Sarvam Saaras v4 writes down what she said.
3. **Our rules**, in Java, read simple sentences. If they are unsure, the chat model says what happened.
4. **Java checks** the products and prices, and works out every amount.
5. **She confirms.** Only then is it saved.
6. **The database** keeps her own records.
7. **Answers, advice, bills and loan papers** are written by Java from those records.
8. **Read aloud:** Sarvam Bulbul v3 speaks the answer.

Yellow is her, white is our Java code and purple is AI. The chat model also reads unusual questions and drafts messages to customers.

| Part | Built with |
|---|---|
| Server | Java 21, Spring Boot, H2 database |
| Screens | HTML, CSS and plain JavaScript |
| Speech to text | Sarvam Saaras v4 |
| Generative AI | Sarvam 105B chat model: reads sentences our rules can't, understands unusual questions, drafts messages to customers |
| Text to speech | Sarvam Bulbul v3 |

Reading entries with Claude is also built, but it is off until the account has API credits.

## Run it

The app runs on a computer. A phone on the same Wi-Fi can then open it in its browser.

**First, get the code.** You need [Java 21](https://adoptium.net/temurin/releases/?version=21) and Git. The first start also needs the internet, to download the libraries.

```bash
git clone https://github.com/AksharaSridhar/duo-launch.git
cd duo-launch
```

### On a computer

1. Start the app. On a Mac or Linux:

   ```bash
   ./mvnw spring-boot:run
   ```

   On Windows:

   ```bat
   .\mvnw.cmd spring-boot:run
   ```

2. Open http://localhost:8080 in a browser on that computer.
3. Log in with the [demo account](#demo-account), or create your own.

Press Ctrl+C to stop it. Started this way, the app only accepts connections from the same computer.

### On a phone

Phone browsers allow the microphone only on `https` pages, so this way of starting the app uses https. The script is for a Mac or Linux computer.

1. On the computer, make a certificate. This is needed once:

   ```bash
   scripts/make-phone-certificate.sh
   ```

2. Start the app in phone mode:

   ```bash
   SPRING_PROFILES_ACTIVE=phone ./mvnw spring-boot:run
   ```

3. Connect the phone to the same Wi-Fi, and open the address the app prints, such as `https://192.168.0.14:8443`.
4. The phone warns that the certificate isn't trusted, because no outside authority signed it. On Android choose Advanced, then Proceed. On an iPhone choose Show Details, then visit this website.
5. Log in, and allow the microphone when asked.

Make the certificate again if the computer's Wi-Fi address changes, and once a year. It is kept in `~/.config/duo-launch/https`, outside Git. Only use phone mode on your own Wi-Fi.

### Turn on voice and AI

The microphone, the reading aloud and the AI need a Sarvam key, explained [below](#voice). Without one, typing still works with our own rules.

Records are kept in `data/`, which Git ignores.

### Test it

```bash
./mvnw test
```

## Demo account

The demo account is on by default, so judges can log in and see four months of records straight away. To start the app without it:

```bash
DUO_DEMO_ENABLED=false ./mvnw spring-boot:run
```

The demo is "Kavya Crochet", a crochet business with four products, sales, spending, customers who owe money, payments and a return. The last three weeks are written out day by day; the months before follow a weekly pattern, for the loan summary, and don't change today's stock. Its mobile number and PIN are `duo.demo.mobile` and `duo.demo.pin` in `src/main/resources/application.properties`. Every start with the switch on deletes that one account and makes it again, so the records always end today; anything added to it is lost on the next start. No other account is touched. Turn it off before real users join, since the demo PIN is in Git and anyone using it spends Sarvam credit. Starting without it makes no new demo account but leaves one that is already there.

## Voice

Tap the big microphone, **Speak**, on the Records page, talk for up to 25 seconds, then tap **Stop**. The words appear in the box, where she can correct them before tapping **Next**. Nothing is saved until she confirms.

The app sends the recording to [Sarvam](https://docs.sarvam.ai/api/api-guides-tutorials/speech-to-text/rest-api.md) (Saaras v4, `codemix` mode: Tamil stays in Tamil script, English words in English, numbers as digits) and keeps neither the audio nor the text. The page does not send recordings it heard no speech in, because Sarvam writes words even for silence.

The Sarvam key is read from the `SARVAM_API_KEY` environment variable, or else from `~/.config/duo-launch/sarvam-key`. Neither is in this repository. On a Mac, to save the key from the clipboard:

```bash
mkdir -p ~/.config/duo-launch && pbpaste > ~/.config/duo-launch/sarvam-key && chmod 600 ~/.config/duo-launch/sarvam-key
```

Without a key the microphone is hidden, and the week is read aloud only if the phone has a voice of its own for the language. Phone browsers only allow the microphone on `https` pages, so voice works at http://localhost:8080 on this computer but not at the computer's address over plain http. To use voice on a phone, see [On a phone](#on-a-phone).

<details>
<summary><b>Add it to the phone's home screen</b></summary>

She can add Duo Launch to her phone's home screen. It then has its own icon and opens on the whole screen, without the browser's bars. Profile shows how, or a button that does it where the browser offers one. `manifest.json` and the `icon-*.png` files, made from `logo.svg`, describe the app to the phone. It still needs the connection to this computer; it doesn't work offline.

[Browsers install an app only from https or localhost](https://developer.mozilla.org/en-US/docs/Web/Progressive_web_apps/Guides/Making_PWAs_Installable). With the certificate above, which no outside authority signed, an Android phone may only add a shortcut that opens in the browser. A web address with a normal certificate avoids this.

</details>

## Accounts and privacy

- Each owner can only see and change her own products and records.
- PINs are stored as BCrypt hashes. Five wrong PINs in a row lock the account for 15 minutes.
- The browser remembers the last mobile number that logged in, so next time only the PIN is needed. "Use another number" forgets it. The PIN is never kept.
- Every new account gets a 12-digit recovery code, shown once, to write down. "Forgot PIN?" on the login form takes the code and a new PIN, and then gives a new code, because each works once. Older accounts can get one in Profile, which asks for the PIN. Codes are stored as BCrypt hashes, and five wrong ones in a row stop codes for 15 minutes without stopping the PIN.
- Someone who loses both the PIN and the code can't get back in. Mobile numbers are not verified yet, since that needs a paid SMS service.
- Before putting the app online, serve it over HTTPS, verify numbers by SMS and limit login attempts per device.

## More about each part

Tap a heading to open it.

<details>
<summary><b>How an entry is read</b></summary>

`EntryParser` turns a sentence into draft entries, and nothing is saved until the owner confirms them. `RuleBasedEntryParser` uses fixed rules. It handles corrections ("8, no no, only 6"), a price for each one, a discount off the usual price ("with 10% discount", "₹20 off", "50 ரூபாய் கம்மியா", "half price", "10% discount for both"), which the check screen shows beside the usual price and works out again if she corrects the count, two customers for one product ("3 murukku to Devi and 2 to Priya"), customers buying ("Lakshmi bought 5 bags" is a sale), money a customer still owes, a customer paying it back later ("Lakshmi paid ₹300", "லக்ஷ்மி 300 ரூபாய் கொடுத்தா"), making and selling in one sentence, numbers said as words ("ten", "ஐநூறு", "rendu", "a dozen", "half", "2k"), earlier days ("yesterday", "முந்தாநாள்", "last Monday", "on 20 December", "3 days ago"; for "last week" she is asked which day), and Tamil written in English letters ("pathu murukku vithen"). A plan or a cancelled order ("Devi cancelled 2 bags", "will buy 3 bags tomorrow") is never read as a sale; she is asked what happened. Money still to pay is saved only with a customer's name. It does not understand misspelt product names or ways of saying things it has no rule for. Amounts, stock and totals are always calculated by Java.

`AssistedEntryParser` runs those rules first. When they are unsure (something is missing, or a number in the sentence is not accounted for), it asks Sarvam's chat model what happened. The model gets her sentence and her product names: no prices, records or account details, so a customer's name goes only if she said it. Java then checks the products, drops any reading with money or a name she didn't say, and works out the amounts. The check screen says when AI helped. Without a key, credit or internet, she gets what the rules found.

`EverydaySentences` holds 30 everyday sentences in Tamil, English and both mixed. The rules alone read 8 correctly; with the model it was 25 to 28 over the last few runs, since its answers vary. On 12 more sentences kept aside, the rules read 2 and the model 10 the first time. To score it again, which uses a little Sarvam credit, run `EverydaySentencesTests` with `DUO_LIVE_AI=true`, `DUO_SARVAM_URL` set to Sarvam's address and the key available; ordinary test runs never call Sarvam.

`ClaudeEntryParser` asks Claude (`claude-opus-5-5`, through Anthropic's Java SDK) what happened, using structured output so the answer always has the same shape. Claude gets her sentence and her product list, nothing else about her. It handles Tamil, English and both mixed, corrections ("8, no no, only 6"), customers buying from her, and money a customer still owes. Claude only says what happened: Java checks that each product is hers and works out every amount. If a safety check declines a request, Anthropic's server-side fallback retries it on another model.

Claude needs Anthropic credentials on this computer: sign in with `ant auth login` (a Claude Console account), or set `ANTHROPIC_API_KEY`. Without them, or if Claude can't be reached within 30 seconds, the app uses `AssistedEntryParser`. Claude is off by default (`duo.claude.enabled=false` in `application.properties`); set it to `true` once the Console organization has API credits.

</details>

<details>
<summary><b>First visit</b></summary>

A new owner gets three tips: add a product, speak a sale, ask a question. Each shows on the page it is about and moves on when she has done it. She can skip them, and Profile can show them again.

</details>

<details>
<summary><b>This week</b></summary>

The This week page covers the last seven days, today included: sales (compared with the seven days before), spending, profit on what she sold (sales less what those things cost to make), money collected from earlier sales, and what customers still owe. Each day is drawn as sales less spending: a green bar with ▲ above the line when she kept money, a red bar with ▼ below it when she spent more than she sold. The chart can also be shown as a table, and the page lists her three best sellers.

At the top, "Listen to your week" reads the week aloud in the language the page is in, and "Read it" shows the same words. `WeekInWords` makes the sentences from the figures Java worked out; no AI writes them. In the Tamil audio amounts are sent as "ரூபாய்", because the voice says "₹" as the English "rupees". Sarvam's text to speech (Bulbul v3) turns them into audio, which takes a few seconds the first time. The words sent to Sarvam include her totals and best seller but no names of customers, her or her business. The server keeps no audio, and the page keeps it only until she logs out or closes it, so hearing the same week again sends nothing. If Sarvam can't be reached, the phone's own voice reads it, if it has one for the language.

</details>

<details>
<summary><b>Ask, the chatbot</b></summary>

A round button with a woman's picture floats over every page once she is logged in. She can drag it anywhere on the page, and it stays there on that device. On a wide screen the chat opens from that spot; on a phone it fills the width. It opens Ask, a chat that answers questions about her business: sales, spending, profit, what is left, who owes her, best sellers, stock, prices, what to make more of, schemes and loans. It covers today, yesterday, the last 7 days, last week, this month and last month. She can tap a question, type one, or tap **Speak**; a spoken question is answered aloud too. It only answers, and saves neither records nor questions.

1. `QuestionRules` looks for the usual words in Tamil, English, and Tamil in English letters. Most questions stop here, which works without Sarvam.
2. When the rules aren't sure, `ModelQuestions` asks Sarvam's chat model (`sarvam-105b-conversations`) to pick what she means from a fixed list. It gets her question and her product names and nothing else, so a customer's name goes only if she said it. The chat says when AI was used.
3. `Answers` looks up the figures and writes the answer with fixed sentences in both languages. No AI writes a word or a number of it, so it can't make up an amount.

Without a key, credit or internet, the rules still answer what they know, and she is told when a question isn't understood. Answers read aloud leave out customers' names. "What to make next" suggests things that sell at a profit and would run out within about two weeks at the last 30 days' pace, which is our own rule of thumb.

</details>

<details>
<summary><b>Messages to customers</b></summary>

"Write a message" in the Ask chat drafts an offer or a greeting for a festival, in Tamil or English. She can add an offer price, and is warned when it would earn her too little.

The same chat model writes the draft from the product's name, its price, the offer price and the occasion. It isn't told her name or her business; Java adds the business name at the end. In tests the model once made up an offer price, so `OfferWriter` refuses any draft with a number she didn't give, or with promises such as free delivery, "new" or "today only". After four refusals, or without Sarvam, she gets a plain message with fixed words. The check can't catch every claim, so the page asks her to read it before sending. The app sends nothing itself: she picks who gets it in WhatsApp.

</details>

<details>
<summary><b>Product photos</b></summary>

She can take or choose a photo for each product, on the form where she adds or changes it. It shows on Products, in her recent records, beside what customers still owe for, and in the best sellers. A product without one shows a small drawing of a parcel. The page cuts the photo to a square of 480 pixels before sending it, which also leaves out where it was taken. The server accepts only small JPEGs. Photos are kept in the database on this computer, only she can open them, and they are not sent to Sarvam or anyone else.

The demo products have drawings, in `src/main/resources/demo`. A photo put in their place on the Products page stays when the demo account is made again.

</details>

<details>
<summary><b>Low stock notifications</b></summary>

When a product runs low she gets a message at login and right after the sale, and a bell on every page counts them. "Mark as read" and "Clear" are kept on that device, until more are sold. Each product has its own number, 3 unless she changes it.

</details>

<details>
<summary><b>Pricing advice</b></summary>

Under each product, the Products page says whether its price earns enough. The aim is that she keeps at least ₹30 of every ₹100 after what it cost to make. That is our own rule of thumb, not an official figure, and the page says so and asks her to check what others charge.

- **Loses money, or keeps less than ₹30 in ₹100:** it suggests the lowest price that keeps enough, rounded up to one she could write on a label. "Change price" fills it in on the form, and nothing changes until she saves.
- **The price is fine, but she sells for less:** it compares with what one really sold for on average in the last 30 days, leaving out anything given away and anything sold before she last changed the price.
- **The price is fine:** it says how low she can go when someone bargains.
- **No cost yet:** it asks for one.

`PriceAdvice` works all of this out in Java with fixed rules; no AI is involved. The advice is only as good as the cost she enters, so the page reminds her to count materials, packing, current and her own time.

In the demo account the coaster set earns too little on purpose, so there is something to show.

</details>

<details>
<summary><b>Correcting a record</b></summary>

Each record has a "Change" button, which opens it in the same boxes used to check a new entry. She can correct any part of it, or delete it after confirming once more. Stock, totals, profit and what customers owe all follow, worked out by Java. A corrected sale keeps the product's cost from the day it was recorded.

A sale can't be deleted, or lowered below what the customer has already paid towards it, until that payment is changed or deleted. The same goes for a sale whose return was taken off what the customer owed. A payment can't be changed to a different customer or a different kind of record, and a return can't become another kind; delete it and record it again.

The list shows five records, then twenty, then twenty older ones each time she asks.

To find an older one, use [the filters](#find-a-record).

</details>

<details>
<summary><b>Returns</b></summary>

"Lakshmi returned 2 murukku" or "தேவி ஒரு பை திருப்பி கொடுத்தா" is a return. It is worth what that customer last paid for one, or the product's price if she isn't known, and the amount can be changed before saving. That comes off what the customer owes first, starting with the sale it came from. Anything left is shown as money to give back. The app doesn't move any money.

Sales and profit are lowered on the day of the return, and This week says how much came back. The bill shows what was returned. "Not damaged, put back in stock" is ticked unless she said it was damaged; a damaged item stays out of stock, and what it cost to make counts as a loss. "Lakshmi returned 300" names no product, so it is a payment.

</details>

<details>
<summary><b>Money owed</b></summary>

A sale can record what the customer still has to pay. The Records screen lists everyone who still owes money and what they bought, with a "Got paid" button. In Recent records, each payment says what it was for. A payment lowers what that customer owes, can't be more than they owe, and doesn't count as a new sale. Payments clear the oldest unpaid sales first.

A customer's name can be in Tamil or English letters: "தேவி" and "Devi" are one customer. `CustomerNames` compares how the names sound, so it needs no list of names. It only joins a Tamil spelling to an English one. "Latha" and "Lata" stay two customers, and if a Tamil name could be either of them, it stays apart too. Tamil writes some sounds alike, so two people whose names sound the same in Tamil can be joined by mistake; adding an initial, such as "Devi K", keeps them apart.

Each customer also has a "Remind" button. It writes a short, polite message in Tamil or English saying how much is still to be paid and for what, which she can change before sending. "WhatsApp" opens WhatsApp with the message ready, and she picks the contact there; on a phone, "Share" offers any app; "Copy" puts it on the clipboard. The app stores no customer phone numbers and sends nothing itself.

</details>

<details>
<summary><b>Bills and receipts</b></summary>

Each sale in Recent records has a "View bill" button. The bill carries her business name and mobile number, what was bought, the total, what is paid and what is still to pay. Everything the same named customer bought that day goes on one bill, and later payments lower what is still to pay. "Share" sends it as a picture, to WhatsApp or any other app, and a browser that can't share pictures saves it instead. "Print or save PDF" prints it. Both carry the same Duo Launch letterhead and faint logo as the loan summary. It is a simple bill, not a GST tax invoice, and says so.

Each payment has a "View receipt" button, for a receipt with the same letterhead and buttons. It lists the sales the money went towards, oldest first, and what the customer still had to pay straight after it, so an old receipt doesn't change.

</details>

<details>
<summary><b>Loan summary</b></summary>

**Bank loan** in the menu opens a one-page business summary she can show a bank, a self-help group or a loan scheme. For the last 3, 6 or 12 months it gives sales, spending, what was left and the profit on what she sold, month by month, with totals and an average month. The average uses only full months since her first record, so the month still going on doesn't pull it down. It also shows the stock in hand at what it cost her, money customers still owe, and her best sellers, with her name, business and mobile number at the top. "Print or save PDF" prints just the summary on a Duo Launch letterhead, with the logo faintly behind the figures; "Share" and "Copy" give it as plain text for WhatsApp or email. It says plainly that the figures are her own records and not checked by an accountant, and lists the papers a bank usually also asks for.

</details>

<details>
<summary><b>Loan application</b></summary>

"Prepare my application", on the Bank loan page and on the Mudra card in Schemes, asks the questions on a Shishu form (loans up to ₹50,000) and lays the answers out on a page to print. Her name, mobile and business are filled in. So are a year's sales: 12 average months, worked out in Java once she has a full month of records, which she can change. The page gives the bank's English names, with Tamil under them when she uses Tamil, and lists the papers to take.

It is a draft to copy from, not the bank's own form, and says so. The longer questions, such as her address and what the loan is for, have a microphone. Speaking adds the words to the box, where she can correct them. What she types stays in the open page: it is not saved or sent, and logging out clears it. A recording goes to Sarvam to be written down, as on Records, and the page says so. Aadhaar, PAN, account numbers and social category are left blank to write by hand, and she is told not to type or speak them.

The questions follow a [Shishu form published by a regional rural bank](https://mpgb.bank.in/inner-pages/mudra_shishu.pdf), dated 2015. We could not open the copy on mudra.org.in, so her bank's form may differ. The ₹50,000 limit is from the [Department of Financial Services](https://financialservices.gov.in/index.php/pradhan-mantri-mudra-yojana-pmmy).

</details>

<details>
<summary><b>Government schemes</b></summary>

**Schemes** in the menu asks seven questions and says which schemes are worth applying for, which to ask about first, and which don't fit, with the reason. It covers TWEES, Kalaignar Kaivinai Thittam and Mudra, and PMFME for food businesses. Her answers are not saved.

The rules are in `SchemeMatcher` and were checked on 26 December 2026. Most come from the official pages linked in the app. The KKT ₹3 lakh limit and the PMFME details come from news reports, and the app says so. When the rules are checked again, change the date in `schemesChecked` in `app.js`.

</details>
