package com.jpoker.ui;

import com.jpoker.model.Card;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class CardView {
    public static Node create(Card card) {
        String suit = suitSymbol(card.getSuit());
        String rank = rankString(card.getRank().name());

        Text text = new Text(rank + "\n" + suit);
        text.setFont(Font.font(14));
        if (card.getSuit() == Card.Suit.HEARTS || card.getSuit() == Card.Suit.DIAMONDS) {
            text.setFill(Color.CRIMSON);
        }

        StackPane pane = new StackPane();
        Rectangle rect = new Rectangle(56, 80);
        rect.getStyleClass().add("card-bg");
        pane.getChildren().addAll(rect, text);
        pane.setAlignment(Pos.CENTER);
        pane.getStyleClass().add("card");
        return pane;
    }

    public static Node placeholder() {
        StackPane pane = new StackPane();
        Rectangle rect = new Rectangle(56, 80);
        rect.getStyleClass().add("card-bg");
        Text text = new Text("?");
        text.setFont(Font.font(18));
        pane.getChildren().addAll(rect, text);
        pane.setAlignment(Pos.CENTER);
        pane.getStyleClass().add("card");
        return pane;
    }

    private static String suitSymbol(Card.Suit s) {
        switch (s) {
            case HEARTS: return "♥";
            case DIAMONDS: return "♦";
            case CLUBS: return "♣";
            case SPADES: return "♠";
            default: return "?";
        }
    }

    private static String rankString(String name) {
        switch (name) {
            case "ACE": return "A";
            case "KING": return "K";
            case "QUEEN": return "Q";
            case "JACK": return "J";
            case "TEN": return "10";
            default:
                // other ranks like TWO, THREE -> use their numeric value via enum name
                try {
                    return String.valueOf(java.lang.Integer.parseInt(name));
                } catch (NumberFormatException e) {
                    // fallback: first letter
                    return name.substring(0, 1);
                }
        }
    }
}
