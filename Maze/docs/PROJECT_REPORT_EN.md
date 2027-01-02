> سند تاریخی پیش از R03. برای دامنه و کد فعلی [تصمیم](REQUIREMENTS.md) و [گزارش فنی](PROJECT_REPORT_FA.md) را بخوانید.

# Maze – Final Testing and Validation Report

## 1. Introduction

This document presents the final testing and validation results for the Maze project.

The purpose of this testing phase is to verify the correctness, reliability, and integration of the maze components, including maze generation, pathfinding algorithms, game logic, user interaction, replay functionality, and data export.

The tests cover normal operation, boundary conditions, invalid inputs, and integration between the main components.

## 2. Testing Objectives

The main objectives of this testing phase are:

- Verify the correctness of maze generation.
- Validate DFS pathfinding and path reconstruction.
- Verify maze boundary and wall collision handling.
- Test manual player movement and game completion.
- Validate replay and recorded search steps.
- Test data export functionality.
- Verify input validation and error handling.
- Ensure that the application builds and all automated tests pass.
- Validate integration between the graphical interface and the underlying maze components.

## 3. Testing Environment

The project was tested using the following environment:

| Component | Version / Tool |
|---|---|
| Programming Language | Java 21 |
| Build System | Apache Maven |
| User Interface | JavaFX |
| Testing Framework | JUnit 5 |
| Version Control | Git |
| Continuous Integration | GitHub Actions |

## 4. Test Coverage

### 4.1 Maze Model

The maze model was tested to verify:

- Correct maze dimensions.
- Valid start and goal positions.
- Walkable and blocked cells.
- Neighbor detection.
- Boundary handling.
- Correct behavior for small mazes.

Special attention was given to edge cases, including single-cell mazes and positions near maze boundaries.

### 4.2 Maze Generation

The maze generator was tested with different dimensions and random seeds.

The tests verify:

- Valid maze generation.
- Deterministic output for identical seeds.
- Correct start and goal placement.
- Connectivity of generated walkable cells.
- Valid paths through generated mazes.
- Rejection of invalid dimensions.

Multiple combinations of maze dimensions and seeds were used to validate generation consistency.

### 4.3 Depth-First Search (DFS)

DFS was tested using both manually constructed mazes and generated mazes.

The tests verify:

- Correct traversal behavior.
- Successful pathfinding when a path exists.
- Correct failure behavior when the goal is unreachable.
- Correct path reconstruction.
- Valid adjacency between consecutive path positions.
- No repeated positions in the final path.
- Correct recording of visited positions and solution steps.

### 4.4 Manual Gameplay

The manual gameplay functionality was tested to verify:

- The player starts at the maze start position.
- The player can move to valid neighboring cells.
- Movement into walls is prevented.
- Movement outside maze boundaries is prevented.
- Reaching the goal completes the game.
- Reset returns the player to the starting position.
- Keyboard movement works when the game board has focus.
- Keyboard input does not move the player when another UI component has focus.

### 4.5 Replay and Recording

The replay and recording components were tested to verify:

- Search steps are recorded correctly.
- Recorded steps preserve their expected order.
- Playback can advance through recorded steps.
- Replay can be reset.
- The final solution path is displayed correctly.

### 4.6 Data Export

The export functionality was tested to verify:

- Correct serialization of maze data.
- Correct preservation of maze dimensions.
- Correct preservation of start and goal positions.
- Correct handling of exported data.

### 4.7 Input Validation and Error Handling

Input validation was tested for invalid and boundary values.

The validation checks include:

- Invalid row and column values.
- Dimensions outside the supported range.
- Invalid numeric seed values.
- Invalid maze generation requests.
- Appropriate error handling without unexpected application termination.

### 4.8 BFS Integration

BFS-related testing and validation are handled by the team member responsible for the BFS implementation.

The final project validation includes the integration of the supported pathfinding components and their corresponding tests.

## 5. Automated Test Results

The automated test suite was executed using Maven.

Command:

```bash
mvn --batch-mode clean verify
```

Final verification result:

| Metric | Result |
|---|---:|
| Total Tests | 22 |
| Passed | 22 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build Status | SUCCESS |

All tests in the reported verification run completed successfully.

## 6. Application Execution Test

The JavaFX application was also launched using:

```bash
mvn javafx:run
```

The application started successfully.

The graphical interface was checked for:

- Maze generation.
- Algorithm selection.
- DFS visualization.
- Manual gameplay.
- Keyboard interaction.
- Player movement.
- Reset functionality.
- Playback controls.
- Status and result messages.

No blocking runtime issue was observed during the manual application test.

## 7. Continuous Integration

The project build and verification process was also checked through GitHub Actions.

The CI checks completed successfully for the submitted branch.

This provides an additional validation step beyond local testing.

## 8. Defects and Issues

During development and testing, the application was checked for input handling, movement restrictions, maze boundaries, and integration issues.

The identified issues within the implemented scope were addressed.

The final verification run completed without test failures or errors.

## 9. Conclusion

The Maze project completed its final testing and validation phase for the implemented functionality.

The maze model, generator, DFS solver, manual gameplay, replay system, and export functionality were tested.

The automated test suite completed successfully with 22 passing tests, and the JavaFX application launched successfully.

The project is ready for team review and integration, subject to the final review of all team-owned components, including BFS.

---

**Report Status:** Final Testing Report

**Project:** Maze

**Java Version:** 21

**Build Tool:** Maven

**Test Framework:** JUnit 5
