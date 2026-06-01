package at.fhv.sysarch.lab3.pipeline;

import at.fhv.sysarch.lab3.animation.AnimationRenderer;
import at.fhv.sysarch.lab3.obj.Face;
import at.fhv.sysarch.lab3.obj.Model;
import at.fhv.sysarch.lab3.pipeline.data.Pair;
import at.fhv.sysarch.lab3.pipeline.push.*;
import com.hackoeur.jglm.Mat4;
import com.hackoeur.jglm.Matrices;
import com.hackoeur.jglm.Vec4;
import javafx.animation.AnimationTimer;
import javafx.scene.paint.Color;

import java.util.Comparator;

public class PushPipelineFactory {

    private static class MatrixContainer {
        public Mat4 matrix = Mat4.MAT4_IDENTITY;
    }

    public static AnimationTimer createPipeline(PipelineData pd) {
        
        // TODO 7. feed into the sink (renderer)
        PushSink sink = new PushSink(pd);

        // TODO 6. perform perspective division to screen coordinates
        PushMapper<Pair<Face, Color>, Pair<Face, Color>> viewportTransform = new PushMapper<>(sink, pair -> {
            Face face = pair.fst();
            Mat4 viewport = pd.getViewportTransform();

            Vec4 pd1 = face.getV1().scale(1.0f / face.getV1().getW());
            Vec4 pd2 = face.getV2().scale(1.0f / face.getV2().getW());
            Vec4 pd3 = face.getV3().scale(1.0f / face.getV3().getW());

            Vec4 s1 = viewport.multiply(pd1);
            Vec4 s2 = viewport.multiply(pd2);
            Vec4 s3 = viewport.multiply(pd3);

            return new Pair<>(new Face(s1, s2, s3, face), pair.snd());
        });

        // TODO 5. perform projection transformation on VIEW SPACE coordinates
        PushMapper<Pair<Face, Color>, Pair<Face, Color>> projectionTransform = new PushMapper<>(viewportTransform, pair -> {
            Face face = pair.fst();
            Mat4 proj = pd.getProjTransform();

            Vec4 v1 = proj.multiply(face.getV1());
            Vec4 v2 = proj.multiply(face.getV2());
            Vec4 v3 = proj.multiply(face.getV3());

            return new Pair<>(new Face(v1, v2, v3, face), pair.snd());
        });

        Pushable<Pair<Face, Color>> lightingTransform;
        if (pd.isPerformLighting()) {
            // TODO 4a. perform lighting in VIEW SPACE
            lightingTransform = new PushMapper<>(projectionTransform, pair -> {
                Face f = pair.fst();
                Color c = pair.snd();
                float shading = f.getN1().toVec3().dot(pd.getLightPos().getUnitVector());
                return new Pair<>(f, c.deriveColor(0, 1, shading, 1));
            });
        } else {
            lightingTransform = projectionTransform;
        }

        // TODO 4. add coloring (space unimportant)
        PushMapper<Face, Pair<Face, Color>> colorTransform = new PushMapper<>(lightingTransform, face -> {
            return new Pair<>(face, pd.getModelColor());
        });

        // TODO 3. perform depth sorting in VIEW SPACE
        PushBuffer<Face> depthBuffer = new PushBuffer<>(colorTransform, Comparator.comparingDouble(face ->
                face.getV1().getZ() + face.getV2().getZ() + face.getV3().getZ()
        ));

        // TODO 2. perform backface culling in VIEW SPACE
        PushFilterStep<Face> cullingFilter = new PushFilterStep<>(depthBuffer, face -> {
            float dotProduct = face.getV1().dot(face.getN1());
            return dotProduct <= 0.0f;
        });

        // TODO 1. perform model-view transformation from model to VIEW SPACE coordinates
        MatrixContainer mvContainer = new MatrixContainer();
        PushMapper<Face, Face> mvTransform = new PushMapper<>(cullingFilter, face -> {
            Mat4 mv = mvContainer.matrix;

            Vec4 v1 = mv.multiply(face.getV1());
            Vec4 v2 = mv.multiply(face.getV2());
            Vec4 v3 = mv.multiply(face.getV3());

            Vec4 n1 = mv.multiply(face.getN1());
            Vec4 n2 = mv.multiply(face.getN2());
            Vec4 n3 = mv.multiply(face.getN3());

            return new Face(v1, v2, v3, n1, n2, n3);
        });

        // TODO: push from the source (model)
        PushSource source = new PushSource(mvTransform);

        return new AnimationRenderer(pd) {
            float totalRotation = 0.0f;

            @Override
            protected void render(float fraction, Model model) {
                totalRotation += fraction;
                double rad = totalRotation % (2 * Math.PI);

                Mat4 rotationMatrix = Matrices.rotate((float) rad, pd.getModelRotAxis());

                mvContainer.matrix = pd.getViewTransform()
                        .multiply(pd.getModelTranslation())
                        .multiply(rotationMatrix);

                source.setModel(model);
                source.pushAll();
            }
        };
    }
}