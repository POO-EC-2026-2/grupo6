package view;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
public class EstiloVisual {
 public static final String MENU="#0C130F", FUNDO="#141C18", PAINEL="#202C24", DESTAQUE="#B9CAA7", TEXTO="#E8E9DC", SECUNDARIO="#A3B3A0", PERIGO="#563C3B";
 public static String fundo(String cor){return "-fx-background-color: "+cor+";";}
 public static Label titulo(String t){Label l=new Label(t);l.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: "+TEXTO+";");return l;}
 public static Label texto(String t){Label l=new Label(t);l.setStyle("-fx-font-size: 14px; -fx-text-fill: "+SECUNDARIO+";");l.setWrapText(true);return l;}
 public static Button botao(String t){return criar(t,false);}
 public static Button botaoPrincipal(String t){return criar(t,true);}
 private static Button criar(String t,boolean p){Button b=new Button(t);b.setStyle("-fx-background-color: "+(p?DESTAQUE:PAINEL)+"; -fx-text-fill: "+(p?MENU:TEXTO)+"; -fx-background-radius: 7; -fx-padding: 12px 18px; -fx-font-size: 14px; -fx-cursor: hand;"+(p?"-fx-font-weight: bold;":""));return b;}
}
