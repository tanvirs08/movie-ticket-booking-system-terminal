# Terminal Version GitHub-এ Upload করার নিয়ম (বাংলা)

## ১. ZIP Extract করুন

`movie-ticket-booking-system-terminal.zip` ফাইলের উপর Right Click করে **Extract All** দিন। Extract করা `movie-ticket-booking-system-terminal` ফোল্ডারটি খুলুন।

## ২. GitHub-এ নতুন Repository তৈরি করুন

1. https://github.com/new খুলুন।
2. Repository name লিখুন: `movie-ticket-booking-system-terminal`
3. Description লিখুন: `Java Console-Based Movie Ticket Booking System`
4. Public নির্বাচন করুন (যদি শিক্ষককে লিংক দিয়ে দেখাতে চান)।
5. Add a README, .gitignore এবং License—এগুলো এখনই GitHub থেকে initialize করবেন না।
6. **Create repository** চাপুন।

## ৩. Project Files Upload করুন

1. নতুন Repository-তে **Add file → Upload files** চাপুন।
2. Extract করা Project Folder-এর ভিতরের সব ফাইল ও ফোল্ডার নির্বাচন করুন।
3. Browser-এর Upload Area-তে Drag and Drop করুন।
4. নিশ্চিত করুন যে `src`, `nbproject`, `docs`, `pom.xml`, `build.xml`, `run.bat`, `README.md` দেখা যাচ্ছে।
5. Commit message লিখুন: `Add Java terminal movie ticket booking system`।
6. **Commit changes** চাপুন।

## ৪. Upload যাচাই করুন

Repository-তে `src/movieticketbooking/` খুলে Java ফাইলগুলো আছে কি না দেখুন। README খুলে Project-এর বিবরণ দেখা যাচ্ছে কি না যাচাই করুন।

## ৫. গুরুত্বপূর্ণ সতর্কতা

- `data/users.txt`, `data/bookings.txt` বা `data/inventory.properties` থাকলে Upload করবেন না। এগুলো চলার সময় তৈরি হওয়া ব্যক্তিগত/স্থানীয় ডেটা। `.gitignore` এগুলোকে বাদ রাখে।
- `build` এবং `dist` Generated Folder; Source Code জমা দেওয়ার জন্য এগুলো প্রয়োজন নেই।
- Payment অংশটি শুধু academic demo; বাস্তব কার্ড বা ব্যাংক পেমেন্ট হয় না।
