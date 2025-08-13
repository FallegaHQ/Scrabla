# Scrabla

A Scrabble game implementation for Android.

## Project Structure

The project is divided into three main packages:

*   `core`: This package contains the heart of the application. It is responsible for the entire game logic, including the rules of Scrabble, game state management (like the board and player scores), and validating player moves. It is designed to be independent of the user interface and network, making it a reusable and testable component.

*   `network`: This package handles all aspects of network communication for multiplayer gameplay. It is responsible for establishing connections between players, sending and receiving game data, and synchronizing the game state across all devices.

*   `ui`: This package is responsible for the user interface. It takes the game state from the `core` package and presents it to the user. It also captures user input, such as playing a word or rearranging tiles, and communicates these actions to the `core` package. It is built using Android's UI toolkit.

## Features

*   **Conforms to Scrabble Game rules (easy to implement Tournament mode if needed)**
*   **Drag and drop UI**
*   **Multiplayer**
*   **Clean implementation**
*   **Reusable**

## Tech Stack

*   **Language:** [Java]
*   **Structure:** [As described above]
*   **Networking:** [Socket]

## Getting Started

To get a local copy up and running follow these simple example steps.

### Prerequisites

*   Just make sure you have the Android SDK

### Installation

1.  Clone the repo
    ```sh
    git clone https://github.com/FallegaHQ/Scrabla.git
    ```
2.  Open the project in Android Studio
3.  Build and run the app

## Contributing

Contributions are what make the open source community such an amazing place to learn, inspire, and create. Any contributions you make are **greatly appreciated**.

If you have a suggestion that would make this better, please fork the repo and create a pull request. You can also simply open an issue with the tag "enhancement".
Don't forget to give the project a star! Thanks again!

1.  Fork the Project
2.  Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3.  Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4.  Push to the Branch (`git push origin feature/AmazingFeature`)
5.  Open a Pull Request

## License & Usage
This repository is provided **for educational and study purposes only**.  
It is **not open source**.  
Any use, reproduction, modification, or distribution of the code for purposes other than  
personal learning is **strictly forbidden** without prior written permission.
