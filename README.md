# Mini Chess Engine

A Mini Chess engine built from scratch in Java, using Minimax search and Piece-Square Tables.

Currently implemented for the Los Alamos ruleset (in `los_alamos.java`),other minichess variants to be added later.Check the Los Alamos variant rules.

## How it Works

* **Board State:** The AI views the capital-lettered pieces as its own and lowercase pieces as the opponent, irrespective of Black and White.
* **Search:** Plain Minimax running at depth 6 (currently without Alpha-Beta pruning; will be updated soon).
* **Evaluation:** Material balance in centipawns (`P=100, N=300, R=500, Q=900`) combined with 6x6 Piece-Square Tables for positional play. Scores are updated at every move before the Minimax search to ensure the search results greater than equal to the current board score.
* **Checkmate & Stalemate:** Checkmate scores are weighted by remaining depth (`100000 + depth`) so the engine prefers the fastest mate and delays losses when losing.
* **Anti-Repetition:** Tracks past board states and applies a small penalty (`-15`) to moves that repeat a previous position.

## How to Run

Compile both files and then run `ai_engine.java`.

## Controls and Move Format

* At startup, enter `1` to play as White or `0` to play as Black.
* Make sure you update the starting board state (currently hardcoded) to match the structure of the real board as viewed from the engine's side.
* On the board, **uppercase** pieces are always the AI (starting at rows `4` and `5`), and **lowercase** pieces are always the player (starting at rows `0` and `1`).
* Enter moves using the format:

```text
<piece><startRow><startCol> <piece><endRow><endCol>
```

**Example:**

```text
p10 p20
```

This moves the pawn at row `1`, col `0` to row `2`, col `0`. Illegal moves are rejected and you will be prompted to try again.

After the match is finished, the engine declares the result—whether it's a stalemate or a win for either side.