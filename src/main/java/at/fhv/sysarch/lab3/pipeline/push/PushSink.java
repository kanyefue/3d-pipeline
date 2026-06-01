package at.fhv.sysarch.lab3.pipeline.push;

import at.fhv.sysarch.lab3.obj.Face;
import at.fhv.sysarch.lab3.pipeline.PipelineData;
import at.fhv.sysarch.lab3.pipeline.data.Pair;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class PushSink implements Pushable<Pair<Face, Color>> {
    private final GraphicsContext gc;
    private final PipelineData pd;

    public PushSink(PipelineData pd) {
        this.pd = pd;
        this.gc = pd.getGraphicsContext();
    }

    @Override
    public void write(Pair<Face, Color> payload) {
        Face face = payload.fst();
        Color color = payload.snd();

        if (Double.isNaN(face.getV1().getX())) {
            return;
        }

        gc.setStroke(color);
        gc.setFill(color);

        double[] xCoords = { face.getV1().getX(), face.getV2().getX(), face.getV3().getX() };
        double[] yCoords = { face.getV1().getY(), face.getV2().getY(), face.getV3().getY() };

        switch (pd.getRenderingMode()) {
            case POINT:
                gc.strokeLine(xCoords[0], yCoords[0], xCoords[0], yCoords[0]);
                gc.strokeLine(xCoords[1], yCoords[1], xCoords[1], yCoords[1]);
                gc.strokeLine(xCoords[2], yCoords[2], xCoords[2], yCoords[2]);
                break;
            case WIREFRAME:
                gc.strokePolygon(xCoords, yCoords, 3);
                break;
            case FILLED:
                gc.fillPolygon(xCoords, yCoords, 3);
                gc.strokePolygon(xCoords, yCoords, 3);
                break;
        }
    }
}