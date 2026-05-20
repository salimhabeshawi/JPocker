# JPoker - Texas Hold'em Poker Game in Java

A complete implementation of Texas Hold'em poker in Java with proper hand evaluation, betting mechanics, and multi-player support.

## Features

- **Texas Hold'em Poker Rules**: Full implementation of standard poker rules
- **Hand Evaluation**: Automatic detection and ranking of all poker hands (royal flush, straight flush, four of a kind, full house, flush, straight, three of a kind, two pair, pair, high card)
- **Multi-Player Support**: Play with 2 or more players
- **Betting System**: Pre-flop, flop, turn, and river betting rounds
- **Blind System**: Small blind and big blind implementation
- **Interactive Console UI**: Play the game from the command line

## Project Structure

```
jpoker/
├── pom.xml
├── src/
│   ├── main/
│   │   └── java/com/jpoker/
│   │       ├── PokerGame.java (Main entry point)
│   │       ├── model/
│   │       │   ├── Card.java (Card representation)
│   │       │   ├── Deck.java (Deck management)
│   │       │   ├── Hand.java (Hand evaluation & ranking)
│   │       │   └── Player.java (Player state)
│   │       └── game/
│   │           └── TexasHoldem.java (Game logic)
│   └── test/
│       └── java/ (Unit tests)
└── README.md
```

## Building the Project

### Prerequisites
- Java 11 or higher
- Maven 3.6+

### Build Commands

```bash
# Compile the project
mvn clean compile

# Package as JAR
mvn package

# Run tests
mvn test
```

## Running the Game

### From Source
```bash
mvn clean compile exec:java -Dexec.mainClass="com.jpoker.PokerGame"
```

### From Compiled JAR
```bash
java -jar target/jpoker-1.0.0.jar
```

## How to Play

1. The game starts with 3 default players (Alice, Bob, Charlie), each with $1000
2. **Small blind**: $0.50
3. **Big blind**: $1.00

### Game Flow

Each round follows the standard Texas Hold'em sequence:

1. **Blinds**: Small blind and big blind post their bets
2. **Hole Cards**: Each player receives 2 private cards
3. **Pre-Flop**: First betting round
4. **Flop**: Three community cards revealed, second betting round
5. **Turn**: Fourth community card revealed, third betting round
6. **River**: Fifth community card revealed, final betting round
7. **Showdown**: Remaining players reveal their hands, best hand wins the pot

### Player Actions

During your turn, you can:
- `fold` - Give up your hand and leave the round
- `call` - Match the current bet
- `check` - Pass without betting (only if no bet to call)
- `raise <amount>` - Increase the bet (must be at least the big blind)

## Hand Rankings

From highest to lowest:
1. **Royal Flush**: A-K-Q-J-10, all same suit
2. **Straight Flush**: Five consecutive cards, all same suit
3. **Four of a Kind**: Four cards of the same rank
4. **Full House**: Three of a kind plus a pair
5. **Flush**: Five cards of the same suit
6. **Straight**: Five consecutive cards
7. **Three of a Kind**: Three cards of the same rank
8. **Two Pair**: Two different pairs
9. **Pair**: Two cards of the same rank
10. **High Card**: None of the above

## Customization

### Change Number of Players
Edit `PokerGame.java` to add/remove players:

```java
players.add(new Player("PlayerName", startingChips));
```

### Adjust Blind Amounts
Modify the constructor call in `PokerGame.java`:

```java
TexasHoldem game = new TexasHoldem(players, smallBlind, bigBlind);
```

## Code Architecture

- **Card Model**: Represents individual playing cards with suit and rank
- **Deck Model**: Manages deck shuffling and card distribution
- **Hand Model**: Evaluates and ranks 5-card poker hands
- **Player Model**: Tracks player state (chips, cards, bets)
- **TexasHoldem Game**: Orchestrates the complete game flow
- **PokerGame Main**: Entry point with game loop

## Future Enhancements

- GUI interface
- Network multiplayer support
- AI opponent
- Hand history logging
- Statistics tracking
- Tournament mode

## License

MIT License

## Contributing

Feel free to fork, enhance, and submit pull requests!
