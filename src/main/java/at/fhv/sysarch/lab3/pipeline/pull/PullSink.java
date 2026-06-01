package at.fhv.sysarch.lab3.pipeline.pull;

import at.fhv.sysarch.lab3.obj.Face;
import at.fhv.sysarch.lab3.pipeline.PipelineData;
import at.fhv.sysarch.lab3.pipeline.data.Pair;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class PullSink {
    private final GraphicsContext gc;
    private final PipelineData pd;

    public PullSink(PipelineData pd) {
        this.pd = pd;
        this.gc = pd.getGraphicsContext();
    }

    public void consume(Pullable<Pair<Face, Color>> finalPipelineStep) {
        while (finalPipelineStep.hasNext()) {
            Pair<Face, Color> payload = finalPipelineStep.pull();
            Face face = payload.fst();
            Color color = payload.snd();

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
}