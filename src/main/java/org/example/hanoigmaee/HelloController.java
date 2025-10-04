package org.example.hanoigmaee;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Cylinder;
import javafx.event.ActionEvent;
import java.util.*;
import java.util.List;
import javafx.scene.control.TextField;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;

public class HelloController {

    @FXML
    private Pane root;

    @FXML
    private Cylinder d1, d2, d3, d4, d5, d6, d7, d8, d9;
    @FXML
    private Rectangle r1, r2, r3, r4, r5, r6, r7, r8, r9;
    @FXML
    private VBox vColor1 , vDiskes1 , vColor2 , vDiskes2 , vColor3 , vDiskes3;

    @FXML
    private TextField txtNumber;

    @FXML
    private Label txtMove;

    private List<Integer> diskes1 = new ArrayList<>();
    private List<Integer> diskes2 = new ArrayList<>();
    private List<Integer> diskes3 = new ArrayList<>();

    private Integer selectedRod = -1;
    private Integer finallRod = -1;

    private final Map<Integer, Cylinder> cylinders = new HashMap<>();
    private final Map<Integer, Rectangle> rectangles = new HashMap<>();

    private int moveNum = 1;

    @FXML
    public void initialize() {
        for (int i = 9; i >= 1; i--) {
            diskes1.add(i);
            cylinders.put(i, (Cylinder) root.lookup("#d" + i));
            rectangles.put(i, (Rectangle) root.lookup("#r" + i));
        }
        root.setFocusTraversable(true);
        root.requestFocus();
    }

    private boolean waitingForDestination = false;

    public void handleKeyPress(KeyEvent event) {
        if (waitingForDestination && selectedRod == -1) {
            return;
        }
        switch (event.getCode()) {
            case Q -> selectRod(1);
            case W -> selectRod(2);
            case E -> selectRod(3);
            default -> System.out.println("Invalid key");
        }
    }

    private void selectRod(int rod) {
        if (selectedRod == -1) {
            if (getRod(rod).isEmpty()) {
                return;
            }
            selectedRod = rod;
            waitingForDestination = true;
            System.out.println("Selected Rod : " + rod);
        } else if (finallRod == -1) {
            if (rod == selectedRod) {
                return;
            }
            finallRod = rod;
            boolean moved = moveDisk(selectedRod, finallRod);
            selectedRod = -1;
            finallRod = -1;
            waitingForDestination = false;
            if (moved) {
                System.out.println("--------------------");
            } else {
                System.out.println("Make a new move");
            }
        }
    }

    private boolean moveDisk(int from, int to) {
        List<Integer> sourceRod = getRod(from);
        List<Integer> targetRod = getRod(to);

        if (sourceRod.isEmpty()) {
            System.out.println("Selected Rod (" + from + ") is Empty !");
            return false;
        }

        int movingDisk = sourceRod.get(sourceRod.size() - 1);
        if (!targetRod.isEmpty() && targetRod.get(targetRod.size() - 1) < movingDisk) {
            System.out.println("Invalid Move because of Rules");
            return false;
        }

        sourceRod.remove(sourceRod.size() - 1);
        targetRod.add(movingDisk);
        moveRectangle(movingDisk, from, to);
        moveCylinder(movingDisk, from, to);
        System.out.println(movingDisk + " : " + from + " --> " + to);
        txtMove.setText("تعداد حرکت ها : " + moveNum);
        moveNum++;
        checkWinCondition();
        return true;
    }

    private void moveRectangle(int disk, int from, int to) {
        VBox fromVBox = getVBox(from, true);
        VBox toVBox = getVBox(to, true);
        Rectangle rect = rectangles.get(disk);

        if (rect != null) {
            double startX = fromVBox.getLayoutX();
            double endX = toVBox.getLayoutX();

            TranslateTransition transition = new TranslateTransition(Duration.millis(500), rect);
            transition.setByX(endX - startX); // تغییر مکان در محور X
            transition.setByY(-30); // بالا بردن دیسک برای جابه‌جایی طبیعی‌تر

            transition.setOnFinished(e -> {
                rect.setTranslateX(0); // بازنشانی موقعیت اولیه
                rect.setTranslateY(0);
                fromVBox.getChildren().remove(rect);
                toVBox.getChildren().add(0, rect);
                rect.setViewOrder(-1);
            });

            transition.play();
        }
    }

    private void moveCylinder(int disk, int from, int to) {
        VBox fromVBox = getVBox(from, false);
        VBox toVBox = getVBox(to, false);
        Cylinder cyl = cylinders.get(disk);

        if (cyl != null) {
            double startX = fromVBox.getLayoutX();
            double endX = toVBox.getLayoutX();

            TranslateTransition transition = new TranslateTransition(Duration.millis(500), cyl);
            transition.setByX(endX - startX); // حرکت نرم در محور X
            transition.setByY(-30); // کمی بالا رفتن قبل از حرکت افقی

            transition.setOnFinished(e -> {
                cyl.setTranslateX(0);
                cyl.setTranslateY(0);
                fromVBox.getChildren().remove(cyl);
                toVBox.getChildren().add(0, cyl);
                cyl.setViewOrder(-1);
            });

            transition.play();
        }
    }


    private List<Integer> getRod(int rodNumber) {
        return switch (rodNumber) {
            case 1 -> diskes1;
            case 2 -> diskes2;
            case 3 -> diskes3;
            default -> throw new IllegalArgumentException("Invalid Rod Number");
        };
    }

    private VBox getVBox(int rod, boolean isRectangle) {
        return switch (rod) {
            case 1 -> isRectangle ? vColor1 : vDiskes1;
            case 2 -> isRectangle ? vColor2 : vDiskes2;
            case 3 -> isRectangle ? vColor3 : vDiskes3;
            default -> throw new IllegalArgumentException("Invalid Rod Number");
        };
    }

    @FXML
    private void setNumOfRings(ActionEvent event) {
        if (!txtNumber.getText().isEmpty()) {
            try {
                int n = Integer.parseInt(txtNumber.getText());
                diskes1.clear();
                diskes2.clear();
                diskes3.clear();
                vDiskes1.getChildren().clear();
                vColor1.getChildren().clear();
                vDiskes2.getChildren().clear();
                vColor2.getChildren().clear();
                vDiskes3.getChildren().clear();
                vColor3.getChildren().clear();
                for (int i = n; i >= 1; i--) {
                    diskes1.add(i);
                    if (cylinders.get(i) != null) {
                        cylinders.get(i).setVisible(true);
                        vDiskes1.getChildren().add(0, cylinders.get(i));
                    }
                    if (rectangles.get(i) != null) {
                        rectangles.get(i).setVisible(true);
                        vColor1.getChildren().add(0, rectangles.get(i));
                    }
                }
                for (int i = n + 1; i <= 9; i++) {
                    if (cylinders.get(i) != null) cylinders.get(i).setVisible(false);
                    if (rectangles.get(i) != null) rectangles.get(i).setVisible(false);
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format");
            }
        }
    }

    private void checkWinCondition() {
        if (diskes1.isEmpty() && diskes2.isEmpty() && isSortedDescending(diskes3)) {
            showWinMessage();
        }
    }

    // بررسی مرتب بودن حلقه‌ها به ترتیب نزولی (بزرگ‌ترین در پایین، کوچک‌ترین در بالا)
    private boolean isSortedDescending(List<Integer> list) {
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i) > list.get(i - 1)) {
                return false;
            }
        }
        return true;
    }

    // نمایش پیام برد
    private void showWinMessage() {
        javafx.application.Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("تبریک!");
            alert.setHeaderText(null);
            alert.setContentText("شما موفق شدید برج هانوی را حل کنید! 🎉");
            alert.showAndWait();
            setNumOfRings(new ActionEvent());
        });
    }
    @FXML
    private void autoSolver() {
        if (diskes1.isEmpty() && diskes2.isEmpty() && isSortedDescending(diskes3)) {
            System.out.println("Already solved!");
            return;
        }

        List<Integer> source = new ArrayList<>(diskes1);
        List<Integer> auxiliary = new ArrayList<>(diskes2);
        List<Integer> target = new ArrayList<>(diskes3);

        moveQueue.clear(); // پاک‌کردن حرکات قبلی
        solveHanoi(source.size(), 1, 3, 2);
        executeMoves();
    }

    private Queue<int[]> moveQueue = new LinkedList<>();

    private void solveHanoi(int n, int from, int to, int aux) {
        if (n == 1) {
            moveQueue.add(new int[]{from, to}); // حرکت را به صف اضافه می‌کنیم
            return;
        }

        solveHanoi(n - 1, from, aux, to);
        moveQueue.add(new int[]{from, to}); // حرکت وسطی
        solveHanoi(n - 1, aux, to, from);
    }

    private void executeMoves() {
        if (moveQueue.isEmpty()) {
            return;
        }

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(0.8), event -> {
            if (!moveQueue.isEmpty()) {
                int[] move = moveQueue.poll(); // دریافت حرکت از صف
                moveDisk(move[0], move[1]); // اجرای حرکت
            }
        }));

        timeline.setCycleCount(moveQueue.size()); // اجرای تمام حرکات
        timeline.play();
    }


}