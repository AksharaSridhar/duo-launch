# Duo Launch

A business assistant, in Tamil and English, that turns everyday conversation into sales records, advice and loan paperwork. It is being built for the GHCI 27 Hackathon, Problem Statement 1.

## Working now

- Create an account with a mobile number and a 6-digit PIN, log in, and change your details or PIN.
- Switch between Tamil and English, and between light and dark mode.
- Add products with a selling price, a cost and stock.
- Type or say what happened in Tamil or English, check what the app understood, then save it.
- See today's sales and spending, recent records and stock.

GenAI, weekly summaries, scheme matching and loan applications are not built yet.

## Run it

You need Java 21.

```bash
./mvnw spring-boot:run
```

Open http://localhost:8080. Records are kept in `data/`, which Git ignores. The app only accepts connections from the same computer.

## Voice

Tap **Speak** on the Records page, talk for up to 25 seconds, then tap **Stop**. The words appear in the box, where she can correct them before tapping **Next**. Nothing is saved until she confirms.

The app sends the recording to [Sarvam](https://docs.sarvam.ai/api/api-guides-tutorials/speech-to-text/rest-api.md) (Saaras v4, `codemix` mode: Tamil stays in Tamil script, English words in English, numbers as digits) and keeps neither the audio nor the text. The page does not send recordings it heard no speech in, because Sarvam writes words even for silence.

The Sarvam key is read from the `SARVAM_API_KEY` environment variable, or else from `~/.config/duo-launch/sarvam-key`. Neither is in this repository. To save the key from the clipboard:

```bash
mkdir -p ~/.config/duo-launch && pbpaste > ~/.config/duo-launch/sarvam-key && chmod 600 ~/.config/duo-launch/sarvam-key
```

Without a key the microphone is hidden. Phone browsers only allow the microphone on `https` pages, so voice works at http://localhost:8080 on this computer, but not yet on a phone opening the computer's address.

## Test it

```bash
./mvnw test
```

## Accounts and privacy

- Each owner can only see and change her own products and records.
- PINs are stored as BCrypt hashes. Five wrong PINs in a row lock the account for 15 minutes.
- Mobile numbers are not verified yet, and there is no way to reset a forgotten PIN.
- Before putting the app online, serve it over HTTPS, verify numbers by SMS and limit login attempts per device.

## Money owed

A sale can record what the customer still has to pay. The Records screen lists everyone who still owes money, with a "Got paid" button. A payment lowers what that customer owes, can't be more than they owe, and doesn't count as a new sale.

## How an entry is read

`EntryParser` turns a sentence into draft entries, and nothing is saved until the owner confirms them. `RuleBasedEntryParser` uses fixed rules. It handles corrections ("8, no no, only 6"), a price for each one, customers buying ("Lakshmi bought 5 bags" is a sale), money a customer still owes, a customer paying it back later ("Lakshmi paid ₹300", "லக்ஷ்மி 300 ரூபாய் கொடுத்தா"), making and selling in one sentence, numbers said as words ("ten", "ஐநூறு", "rendu", "a dozen", "half", "2k"), earlier days ("yesterday", "நேத்து", "3 days ago"), and Tamil written in English letters ("pathu murukku vithen"). It does not understand misspelt product names or ways of saying things it has no rule for; she fixes those on the check screen. Amounts, stock and totals are always calculated by Java.

`ClaudeEntryParser` asks Claude (`claude-opus-5-5`, through Anthropic's Java SDK) what happened, using structured output so the answer always has the same shape. Claude gets her sentence and her product list, nothing else about her. It handles Tamil, English and both mixed, corrections ("8, no no, only 6"), customers buying from her, and money a customer still owes. Claude only says what happened: Java checks that each product is hers and works out every amount. If a safety check declines a request, Anthropic's server-side fallback retries it on another model.

Claude needs Anthropic credentials on this computer: sign in with `ant auth login` (a Claude Console account), or set `ANTHROPIC_API_KEY`. Without them, or if Claude can't be reached within 30 seconds, the app uses `RuleBasedEntryParser`. Claude is off by default (`duo.claude.enabled=false` in `application.properties`); set it to `true` once the Console organization has API credits.
