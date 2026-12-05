# Hnefatafl

A JavaFX implementation of Hnefatafl, the Viking board game in which the defenders try to get their king to a corner of the board while the attackers try to surround and capture him. You can play against a bot at several difficulty levels, and undo and redo moves.

## About this repository

This was my final project for my software technician year, which ended in May 2024, when the project was finished.

I originally kept it in a git account I made specifically for that year. I've since lost access to that account, so I copied the project files and pushed them here to my own GitHub. That's why the history starts with a single commit instead of the original development history.

## Project structure

- `src/main/java/game`: the board, pieces, players and positions
- `src/main/java/logic`: move rules, paths and the bot (`BotLogic`)
- `src/main/java/controllers`: JavaFX controllers for the start screen, difficulty selection and game board
- `src/main/java/mainFrame.java`: application entry point
- `src/main/resources`: FXML layouts, images and the stylesheet

## Running

Requires Java 17 and JavaFX 17. Open the project in IntelliJ IDEA as a Gradle project and run `mainFrame`.
