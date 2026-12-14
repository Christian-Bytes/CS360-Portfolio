# CS 360 Portfolio

Hi, I'm Christian Drew. This repo is my portfolio for SNHU CS 360, Mobile Architecture and Programming.

## My App

My app is called Auto Parts Inventory. It is the Option 1 inventory app I built for Project Three.

Here is what it does:

- You can log in or create an account. The accounts are saved in a SQLite database.
- After you log in, you see a grid of parts. It shows the part name, part number, location, and quantity.
- You can add a new part with the Add Item button.
- You can press + or - to change how many of a part you have.
- You can delete a part. The app asks first so you don't delete one by mistake.
- If a part gets down to 2 or less, the app can send a low stock text message. It asks for SMS permission first. If you say no, the app still works and the low parts are still marked in the grid.

## What I Built It With

- Java in Android Studio
- SQLite for the database
- RecyclerView for the inventory grid
- Min SDK 34 and target SDK 37

## How to Run It

1. Download or clone this repo.
2. Open the folder in Android Studio and let it sync.
3. Pick an emulator and press the Run button.

## Files

- `ChristianDrew_Option1_Inventory_App_ProjectThree.zip` is my finished app code from Project Three. It has the UI I designed in Project Two built into it.
- `ChristianDrew_Option1_Inventory_App_Launch_Plan.docx` is my launch plan for the app.
- The project folders in this repo are the same code, so you can look at it without unzipping.

## Reflection

**What was the app for and what user needs did it address?**

The goal was an app to keep track of inventory. I made mine for auto parts. The user needed to log in, see all their parts in one place, add and remove parts, change how many they have, and get a text when something is running low. I pictured someone working in a parts room who is busy and just wants to see what they have without a lot of steps.

**What screens and features did I need, and how did the UI keep users in mind?**

I used four screens: login, the inventory grid, add item, and an SMS settings screen. The grid shows the name, part number, location, and quantity on each card, with + and - buttons right there so you don't have to open another screen. Low parts are marked so they stand out. Buttons stay off until the fields are filled in, so the user can't save something empty. I think the design worked because it is simple and the main things are one tap away.

**How did I approach coding the app?**

I built it in small pieces. I did the login first, then the database, then the grid, then add and delete, and the SMS alerts last. I put all my text in strings.xml and commented my classes so I could follow my own code later. Doing it this way meant I always had something that worked. I will use the same approach on future projects, including my capstone.

**How did I test it and why does that matter?**

I tested each piece on the emulator before moving on. I made accounts, tried a wrong password, tried a username that was already taken, added and deleted parts, and closed and reopened the app to make sure the data stayed. I also tested the SMS permission both ways, allowing it and denying it, and made sure the app still worked when it was denied. I also ran lint and fixed the warnings. Testing as I went showed me problems right away, while I still knew what I had just changed.

**Where did I have to innovate to get past a challenge?**

The emulator was one of the hardest parts at first. It would close on me, open behind other windows, or show a different app than the one I was working on. Testing the SMS alert was hard too, because the Messages app on the emulator wanted a Google sign-in. I checked the logs to make sure the texts were actually sent. Learning my way around all the folders and files in an Android Studio project also took time.

**What part shows my skills the best?**

I think the database is my strongest part. I used SQLite with one table for users and one for items. Passwords are hashed instead of saved as plain text, and every add, update, and delete saves right away. My background is in industrial controls, where you have to keep track of real parts and data has to be right, so this part made the most sense to me.
