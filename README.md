# Weight Tracker App

**Briefly summarize the requirements and goals of the app you developed. What user needs was this app designed to address?**

The Weight Tracker app was designed to provide users with a simple and intuitive platform to log, monitor, and manage their daily weight. The primary goal was to create a persistent local database where users can record their weight over time, update past entries, and delete mistakes. This addresses the user need for a private, easily accessible, and visually organized method to track their fitness journey and stay motivated toward a target weight.

**What screens and features were necessary to support user needs and produce a user-centered UI for the app? How did your UI designs keep users in mind? Why were your designs successful?**

The app required a Login/Registration screen to ensure data privacy, and a main Grid screen to display the logged weights in an organized manner. A pop-up dialog was also necessary for adding or editing entries without navigating away from the main view. The UI design kept users in mind by using a clean, minimalist layout with clear typography, intuitive icons, and consistent spacing. The designs were successful because they minimized cognitive load, allowing users to quickly log their data and view their progress without being overwhelmed by unnecessary features.

**How did you approach the process of coding your app? What techniques or strategies did you use? How could those techniques or strategies be applied in the future?**

I approached the coding process by breaking the project down into manageable components: UI layout, database setup, and activity logic. I used separation of concerns, isolating the data layer (SQLite database helper) from the presentation layer (Activities and Adapters). I also utilized RecyclerView for efficient list rendering. These strategies of modular design are fundamental and can be applied to future projects to ensure code is maintainable, scalable, and easier to debug.

**How did you test to ensure your code was functional? Why is this process important, and what did it reveal?**

Testing was conducted iteratively using the Android Emulator. I verified each component as it was built: checking database inserts, ensuring the grid updated correctly, and validating the login logic. I also tested edge cases, such as the user denying SMS permissions, to ensure the app didn't crash. This process is crucial because it catches bugs early and ensures a smooth user experience. Testing revealed minor issues, such as the need to handle empty input fields gracefully, which were subsequently fixed to improve robustness.

**Consider the full app design and development process from initial planning to finalization. Where did you have to innovate to overcome a challenge?**

One challenge was integrating the SMS notification feature seamlessly without disrupting the core app experience if permissions were denied. I overcame this by decoupling the permission request from the main flow of adding a weight. The app checks for the permission only when a specific goal is met, and gracefully falls back to standard functionality if the user chooses to keep notifications disabled, ensuring the app remains fully functional regardless of their privacy choices.

**In what specific component of your mobile app were you particularly successful in demonstrating your knowledge, skills, and experience?**

I was particularly successful in designing and implementing the SQLite database and its integration with the RecyclerView. Establishing a robust database helper class that handles all CRUD operations efficiently and connecting it to a custom adapter demonstrated a strong understanding of Android's data management and UI binding capabilities. The resulting smooth and responsive grid view highlights these skills effectively.