package at.fhv.sysarch.lab3;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

import at.fhv.sysarch.lab3.obj.Model;
import at.fhv.sysarch.lab3.obj.ObjLoader;
import at.fhv.sysarch.lab3.pipeline.PipelineData;
import at.fhv.sysarch.lab3.pipeline.PullPipelineFactory;
import at.fhv.sysarch.lab3.pipeline.PushPipelineFactory;
import at.fhv.sysarch.lab3.rendering.RenderingMode;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {
    private final static int VIEW_WIDTH  = 860;
    private final static int VIEW_HEIGHT = 540;

    private final static int SCENE_WIDTH  = VIEW_WIDTH * 2;
    private final static int SCENE_HEIGHT = VIEW_HEIGHT * 2;

    private boolean usePushPipeline = true;
    private AnimationTimer anim1, anim2, anim3, anim4;
    private Canvas c1, c2, c3, c4;

    @Override
    public void start(Stage stage) throws IOException {
        
        BorderPane root = new BorderPane();
        root.setBackground(new Background(new BackgroundFill(Color.BLACK, CornerRadii.EMPTY, Insets.EMPTY)));
        
        Scene s = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT + 50);

        c1 = new Canvas(VIEW_WIDTH, VIEW_HEIGHT);
        c2 = new Canvas(VIEW_WIDTH, VIEW_HEIGHT);
        c3 = new Canvas(VIEW_WIDTH, VIEW_HEIGHT);
        c4 = new Canvas(VIEW_WIDTH, VIEW_HEIGHT);

        GridPane grid = new GridPane();
        grid.add(c1, 0, 0);
        grid.add(c2, 1, 0);
        grid.add(c3, 0, 1);
        grid.add(c4, 1, 1);

        root.setCenter(grid);

        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER);
        topBar.setBackground(new Background(new BackgroundFill(Color.DARKGRAY, CornerRadii.EMPTY, Insets.EMPTY)));

        ComboBox<String> modelSelector = new ComboBox<>();
        modelSelector.getItems().addAll("teapot.obj", "cube.obj", "triangles.obj");
        modelSelector.setValue("teapot.obj");
        modelSelector.setStyle("-fx-font-size: 14px;");


        ToggleButton pipelineToggle = new ToggleButton("Modus: PUSH Pipeline");
        pipelineToggle.setSelected(true);
        pipelineToggle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        topBar.getChildren().addAll(modelSelector, pipelineToggle);
        root.setTop(topBar);
        
        modelSelector.setOnAction(e -> {
            loadAndRun(modelSelector.getValue());
        });

        pipelineToggle.setOnAction(e -> {
            usePushPipeline = pipelineToggle.isSelected();
            pipelineToggle.setText(usePushPipeline ? "Modus: PUSH Pipeline" : "Modus: PULL Pipeline");
            loadAndRun(modelSelector.getValue());
        });

        stage.setScene(s);
        stage.setTitle("Simple CG Pipeline - Lab 3");
        stage.show();

        loadAndRun("teapot.obj");
    }

    private void loadAndRun(String modelFileName) {
        
        if (anim1 != null) {
            anim1.stop();
            anim2.stop();
            anim3.stop();
            anim4.stop();
        }

        //loading of models
        File f = new File("./resources/" + modelFileName);
        
        try {
            Optional<Model> om = ObjLoader.loadModel(f);

            om.ifPresent(m -> {
                PipelineData pd1 = new PipelineData.Builder(c1, m, VIEW_WIDTH, VIEW_HEIGHT)
                                        .setModelColor(Color.ORANGE)
                                        .build();

                PipelineData pd2 = new PipelineData.Builder(c2, m, VIEW_WIDTH, VIEW_HEIGHT)
                                        .setModelColor(Color.DARKGREEN)
                                        .setRenderingMode(RenderingMode.WIREFRAME)
                                        .build();

                PipelineData pd3 = new PipelineData.Builder(c3, m, VIEW_WIDTH, VIEW_HEIGHT)
                                        .setModelColor(Color.RED)
                                        .setRenderingMode(RenderingMode.FILLED)
                                        .build();

                PipelineData pd4 = new PipelineData.Builder(c4, m, VIEW_WIDTH, VIEW_HEIGHT)
                                        .setModelColor(Color.BLUE)
                                        .setRenderingMode(RenderingMode.FILLED)
                                        .setPerformLighting(true)
                                        .build();

                if (usePushPipeline) {
                    anim1 = PushPipelineFactory.createPipeline(pd1);
                    anim2 = PushPipelineFactory.createPipeline(pd2);
                    anim3 = PushPipelineFactory.createPipeline(pd3);
                    anim4 = PushPipelineFactory.createPipeline(pd4);
                } else {
                    anim1 = PullPipelineFactory.createPipeline(pd1);
                    anim2 = PullPipelineFactory.createPipeline(pd2);
                    anim3 = PullPipelineFactory.createPipeline(pd3);
                    anim4 = PullPipelineFactory.createPipeline(pd4);
                }

                anim1.start();
                anim2.start();
                anim3.start();
                anim4.start();
            });
            
            if (!om.isPresent()) {
                System.err.println("Error: Could not parse " + modelFileName + "!");
            }
            
        } catch (IOException e) {
            System.err.println("Error reading file " + modelFileName + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}