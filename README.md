# JPoker

## How to run

### Linux / macOS

- Build and run directly with Maven:

```bash
mvn clean compile exec:java -Dexec.mainClass="com.jpoker.PokerGame"
```

- Or package and run the JAR:

```bash
mvn package
java -jar target/jpoker-1.0.0.jar
```

### Windows (CMD)

- Build and run directly with Maven:

```cmd
mvn clean compile exec:java -Dexec.mainClass="com.jpoker.PokerGame"
```

- Or package and run the JAR:

```cmd
mvn package
java -jar target\jpoker-1.0.0.jar
```

### Windows (PowerShell)

- Build and run directly with Maven:

```powershell
mvn clean compile exec:java -Dexec.mainClass='com.jpoker.PokerGame'
```

- Or package and run the JAR:

```powershell
mvn package
java -jar target\jpoker-1.0.0.jar
```

## How to play (Texas Hold'em - concise rules)

- Players: 2 or more. Each player is dealt 2 private (hole) cards.
- Objective: make the best 5-card poker hand using any combination of your 2 hole cards and 5 community cards.
- Blinds: the two players left of the dealer post the small and big blind to start the pot.
- Betting rounds (in order):
  1. Pre-flop — after hole cards are dealt.
  2. Flop — 3 community cards revealed.
  3. Turn — 4th community card revealed.
  4. River — 5th community card revealed.
- On your turn you can: `fold` (quit the hand), `check` (pass if no bet), `call` (match current bet), or `raise <amount>` (increase the bet).
- After the final betting round remaining players enter the showdown; highest-ranked hand wins the pot.
- Standard hand rankings (high → low): Royal Flush, Straight Flush, Four of a Kind, Full House, Flush, Straight, Three of a Kind, Two Pair, Pair, High Card.

That's all — run the commands above to start the game and follow the betting flow to play.
