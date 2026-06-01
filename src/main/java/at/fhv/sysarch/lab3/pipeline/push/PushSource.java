package at.fhv.sysarch.lab3.pipeline.push;

import at.fhv.sysarch.lab3.obj.Face;
import at.fhv.sysarch.lab3.obj.Model;
import com.hackoeur.jglm.Vec4;

public class PushSource {
    private final Pushable<Face> successor;
    private Model currentModel;

    public PushSource(Pushable<Face> successor) {
        this.successor = successor;
    }

    public void setModel(Model model) {
        this.currentModel = model;
    }

    public void pushAll() {
        if (currentModel != null) {
            for (Face face : currentModel.getFaces()) {
                successor.write(face);
            }
            // End-of-Frame Signal
            Face flushFace = new Face(
                    new Vec4(0, 0, 0, PushFilterStep.FLUSH_SIGNAL),
                    new Vec4(0, 0, 0, 0),
                    new Vec4(0, 0, 0, 0),
                    new Vec4(0, 0, 0, 0),
                    new Vec4(0, 0, 0, 0),
                    new Vec4(0, 0, 0, 0)
            );
            successor.write(flushFace);
        }
    }
}