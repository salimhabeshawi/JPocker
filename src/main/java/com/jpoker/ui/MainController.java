package com.jpoker.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;

import com.jpoker.model.Card;
import com.jpoker.model.Player;

import java.util.ArrayList;
import java.util.List;

public class MainController {
    @FXML
    private VBox playersContainer;
    @FXML
    private HBox communityCardsBox;
    @FXML
    private Label potLabel;
    @FXML
    private Label gameStatus;
    @FXML
    private Label actionLabel;
    
    @FXML
    private Button newGameButton;
    @FXML
    private Button flopButton;
    @FXML
    private Button turnButton;
    @FXML
    private Button riverButton;
    @FXML
    private Button showdownButton;
    @FXML
    private Button checkButton;
    @FXML
    private Button betButton;
    @FXML
    private Button callButton;
    @FXML
    private Button foldButton;
    @FXML
    private TextField betInput;

    private GameEngine game;
    private List<Player> players;

    @FXML
    public void initialize() {
        players = new ArrayList<>();
        players.add(new Player("Alice", 1000));
        players.add(new Player("Bob", 1000));
        
        game = new GameEngine(players);
    }

    @FXML
    private void onNewGame() {
        game.reset();
        updateUI();
        enableActionButtons();
    }

    @FXML
    private void onFlop() {
        game.dealFlop();
        updateUI();
        actionLabel.setText("Flop dealt. Betting round started.");
    }

    @FXML
    private void onTurn() {
        game.dealTurn();
        updateUI();
        actionLabel.setText("Turn dealt. Betting round started.");
    }

    @FXML
    private void onRiver() {
        game.dealRiver();
        updateUI();
        actionLabel.setText("River dealt. Final betting round started.");
    }

    @FXML
    private void onShowdown() {
        Player winner = game.determineWinner();
        game.awardPot(winner);
        gameStatus.setText("Winner: " + winner.getName() + " with $" + (int)game.getPot());
        updateUI();
        disableActionButtons();
    }

    @FXML
    private void onCheck() {
        game.check();
        if (game.isBettingRoundOver()) {
            actionLabel.setText("Betting round over. Ready for next street.");
            flopButton.setDisable(game.getGameState() != GameEngine.GameState.PRE_FLOP);
            turnButton.setDisable(game.getGameState() != GameEngine.GameState.FLOP);
            riverButton.setDisable(game.getGameState() != GameEngine.GameState.TURN);
            showdownButton.setDisable(game.getGameState() != GameEngine.GameState.RIVER);
            disableActionButtons();
        } else {
            actionLabel.setText(game.getCurrentPlayer().getName() + "'s turn.");
        }
        updateUI();
    }

    @FXML
    private void onBet() {
        try {
            double amount = Double.parseDouble(betInput.getText());
            if (amount <= 0 || amount > game.getCurrentPlayer().getChips()) {
                actionLabel.setText("Invalid bet amount!");
                return;
            }
            game.bet(amount);
            betInput.clear();
            if (game.isBettingRoundOver()) {
                actionLabel.setText("Betting round over. Ready for next street.");
                disableActionButtons();
                enableStreetButtons();
            } else {
                actionLabel.setText(game.getCurrentPlayer().getName() + "'s turn.");
            }
            updateUI();
        } catch (NumberFormatException e) {
            actionLabel.setText("Invalid bet amount!");
        }
    }

    @FXML
    private void onCall() {
        game.call();
        if (game.isBettingRoundOver()) {
            actionLabel.setText("Betting round over. Ready for next street.");
            disableActionButtons();
            enableStreetButtons();
        } else {
            actionLabel.setText(game.getCurrentPlayer().getName() + "'s turn.");
        }
        updateUI();
    }

    @FXML
    private void onFold() {
        game.fold();
        actionLabel.setText(players.get(0).getName() + " folded.");
        if (game.getPlayers().stream().filter(p -> !p.isFolded()).count() == 1) {
            Player winner = game.getPlayers().stream().filter(p -> !p.isFolded()).findFirst().orElse(null);
            game.awardPot(winner);
            gameStatus.setText("Winner: " + winner.getName());
            disableActionButtons();
        } else {
            actionLabel.setText(game.getCurrentPlayer().getName() + "'s turn.");
        }
        updateUI();
    }

    private void updateUI() {
        updatePlayersView();
        updateCommunityCards();
        potLabel.setText("$" + (int)game.getPot());
        gameStatus.setText("Game State: " + game.getGameState());
    }

    private void updatePlayersView() {
        playersContainer.getChildren().clear();

        for (Player p : game.getPlayers()) {
            HBox row = new HBox(10);
            
            Label name = new Label(p.getName());
            name.setMinWidth(100);
            name.setFont(Font.font(14));
            if (p == game.getCurrentPlayer()) {
                name.setStyle("-fx-font-weight:bold;-fx-text-fill:#FF6600;");
            }

            HBox cardsBox = new HBox(6);
            cardsBox.getStyleClass().add("cards-box");
            for (Card c : p.getHoleCards()) {
                cardsBox.getChildren().add(CardView.create(c));
            }
            if (p.getHoleCards().isEmpty()) {
                cardsBox.getChildren().add(CardView.placeholder());
                cardsBox.getChildren().add(CardView.placeholder());
            } else if (p.getHoleCards().size() == 1) {
                cardsBox.getChildren().add(CardView.placeholder());
            }

            Label status = new Label();
            status.setMinWidth(80);
            if (p.isFolded()) {
                status.setText("FOLDED");
                status.setStyle("-fx-text-fill:#FF0000;");
            } else if (p.isAllIn()) {
                status.setText("ALL-IN");
                status.setStyle("-fx-text-fill:#FF9900;");
            } else {
                status.setText("Active");
                status.setStyle("-fx-text-fill:#00AA00;");
            }

            Label chips = new Label("$" + (int)p.getChips());
            Label currentBet = new Label("Bet: $" + (int)p.getCurrentBet());

            Region spacer = new Region();
            spacer.setPrefWidth(20);

            row.getChildren().addAll(name, cardsBox, status, chips, currentBet);
            row.getStyleClass().add("player-row");
            playersContainer.getChildren().add(row);
        }
    }

    private void updateCommunityCards() {
        communityCardsBox.getChildren().clear();
        for (Card c : game.getCommunityCards()) {
            communityCardsBox.getChildren().add(CardView.create(c));
        }
        // Fill remaining spots with placeholders
        int remaining = 5 - game.getCommunityCards().size();
        for (int i = 0; i < remaining; i++) {
            communityCardsBox.getChildren().add(CardView.placeholder());
        }
    }

    private void enableActionButtons() {
        checkButton.setDisable(false);
        betButton.setDisable(false);
        callButton.setDisable(false);
        foldButton.setDisable(false);
        disableStreetButtons();
    }

    private void disableActionButtons() {
        checkButton.setDisable(true);
        betButton.setDisable(true);
        callButton.setDisable(true);
        foldButton.setDisable(true);
    }

    private void enableStreetButtons() {
        if (game.getGameState().ordinal() < GameEngine.GameState.RIVER.ordinal()) {
            switch (game.getGameState()) {
                case PRE_FLOP:
                    flopButton.setDisable(false);
                    break;
                case FLOP:
                    turnButton.setDisable(false);
                    break;
                case TURN:
                    riverButton.setDisable(false);
                    break;
                case RIVER:
                    showdownButton.setDisable(false);
                    break;
            }
        }
    }

    private void disableStreetButtons() {
        flopButton.setDisable(true);
        turnButton.setDisable(true);
        riverButton.setDisable(true);
        showdownButton.setDisable(true);
    }
}
