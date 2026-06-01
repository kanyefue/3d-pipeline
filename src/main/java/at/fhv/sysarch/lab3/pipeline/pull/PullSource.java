package at.fhv.sysarch.lab3.pipeline.pull;

import at.fhv.sysarch.lab3.obj.Face;
import at.fhv.sysarch.lab3.obj.Model;
import java.util.Collections;
import java.util.Iterator;

public class PullSource implements Pullable<Face> {
    private Iterator<Face> faceIterator = Collections.emptyIterator();

    public void setModel(Model model) {
        if (model != null) {
            this.faceIterator = model.getFaces().iterator();
        }
    }

    @Override
    public boolean hasNext() {
        return faceIterator.hasNext();
    }

    @Override
    public Face pull() {
        return faceIterator.next();
    }
}