package net.mrconqueso.oritech_reframed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.mrconqueso.oritech_reframed.PipeFacades;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.init.BlockContent;

import java.util.ArrayList;
import java.util.List;

import static net.neoforged.neoforge.client.model.IQuadTransformer.POSITION;
import static net.neoforged.neoforge.client.model.IQuadTransformer.STRIDE;
import static net.neoforged.neoforge.client.model.IQuadTransformer.UV0;

final class FramedPipeModel extends BakedModelWrapper<BakedModel> {
    private static final ResourceLocation FRAME = ResourceLocation.fromNamespaceAndPath("oritech", "block/framed_pipe");
    private static final ModelProperty<MaterialModel> MATERIAL_MODEL = new ModelProperty<>();

    private record MaterialModel(BlockState state, BakedModel model, ModelData data) {
        ChunkRenderTypeSet renderTypes(RandomSource random) {
            return model.getRenderTypes(state, random, data);
        }
    }

    FramedPipeModel(BakedModel originalModel) {
        super(originalModel);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter world, BlockPos pos, BlockState state, ModelData entityData) {
        ModelData pipeData = super.getModelData(world, pos, state, entityData);
        BlockState material = entityData.get(PipeFacadeModels.MATERIAL);
        if (material == null) {
            return pipeData;
        }
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(material);
        ModelData materialData = model.getModelData(world, pos, material, ModelData.EMPTY);
        return pipeData.derive().with(MATERIAL_MODEL, new MaterialModel(material, model, materialData)).build();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        ChunkRenderTypeSet pipeTypes = super.getRenderTypes(state, random, data);
        MaterialModel material = data.get(MATERIAL_MODEL);
        return material == null ? pipeTypes : ChunkRenderTypeSet.union(pipeTypes, material.renderTypes(random));
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        MaterialModel material = data.get(MATERIAL_MODEL);
        if (material != null) {
            return material.model().getParticleIcon(material.data());
        }
        BlockState state = data.get(PipeFacadeModels.MATERIAL);
        return state == null ? super.getParticleIcon(data)
                : Minecraft.getInstance().getBlockRenderer().getBlockModel(state).getParticleIcon(ModelData.EMPTY);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                    ModelData data, @Nullable RenderType layer) {
        MaterialModel material = data.get(MATERIAL_MODEL);
        if (state == null || material == null) {
            return super.getQuads(state, side, random, data, layer);
        }

        List<BakedQuad> quads = new ArrayList<>();
        if (layer == null || super.getRenderTypes(state, random, data).contains(layer)) {
            for (BakedQuad quad : super.getQuads(state, side, random, data, layer)) {
                if (!FRAME.equals(quad.getSprite().contents().name())) {
                    quads.add(quad);
                }
            }
        }
        if (layer == null || material.renderTypes(random).contains(layer)) {
            for (BakedQuad quad : material.model().getQuads(material.state(), side, random, material.data(), layer)) {
                addFacadeQuad(quads, state, quad);
            }
        }
        return quads;
    }

    private static void addFacadeQuad(List<BakedQuad> quads, BlockState state, BakedQuad quad) {
        Direction face = quad.getDirection();
        if (!PipeFacades.connected(state, face)) {
            quads.add(quad);
            return;
        }

        Direction.Axis axis = face.getAxis();
        double boundary = face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : 0;
        for (int vertex = 0; vertex < 4; vertex++) {
            Vec3 position = position(quad.getVertices(), vertex);
            if (Math.abs(axis.choose(position.x, position.y, position.z) - boundary) > 1e-5) {
                quads.add(quad);
                return;
            }
        }

        // Match the width of Oritech's pipe arms at the block boundary.
        int radius = switch (state.getBlock()) {
            case Block block when block == BlockContent.FRAMED_SUPERCONDUCTOR
                    || block == BlockContent.FRAMED_SUPERCONDUCTOR_CONNECTION -> 5;
            case Block block when block == BlockContent.FRAMED_FLUID_PIPE
                    || block == BlockContent.FRAMED_FLUID_PIPE_CONNECTION -> 3;
            default -> 2;
        };
        double min = (8 - radius) / 16.0;
        double max = (8 + radius) / 16.0;
        addStrip(quads, quad, axis, 0, 0, min, 1);
        addStrip(quads, quad, axis, max, 0, 1, 1);
        addStrip(quads, quad, axis, min, 0, max, min);
        addStrip(quads, quad, axis, min, max, max, 1);
    }

    private static void addStrip(List<BakedQuad> quads, BakedQuad quad, Direction.Axis axis,
                                 double minU, double minV, double maxU, double maxV) {
        AABB bounds = switch (axis) {
            case X -> new AABB(0, minU, minV, 1, maxU, maxV);
            case Y -> new AABB(minU, 0, minV, maxU, 1, maxV);
            case Z -> new AABB(minU, minV, 0, maxU, maxV, 1);
        };
        int[] source = quad.getVertices();
        int[] vertices = source.clone();
        Vec3 origin = position(source, 0);
        Vec3 edge1 = position(source, 1).subtract(origin);
        Vec3 edge3 = position(source, 3).subtract(origin);
        Vec3 normal = edge1.cross(edge3);
        double areaSquared = normal.lengthSqr();
        if (areaSquared == 0) {
            return;
        }

        // Project each clipped corner onto the original face so rotated textures keep their scale.
        for (int i = 0; i < 4; i++) {
            Vec3 point = position(source, i);
            Vec3 clipped = new Vec3(Mth.clamp(point.x, bounds.minX, bounds.maxX),
                    Mth.clamp(point.y, bounds.minY, bounds.maxY), Mth.clamp(point.z, bounds.minZ, bounds.maxZ));
            int offset = i * STRIDE;
            vertices[offset + POSITION] = Float.floatToRawIntBits((float) clipped.x);
            vertices[offset + POSITION + 1] = Float.floatToRawIntBits((float) clipped.y);
            vertices[offset + POSITION + 2] = Float.floatToRawIntBits((float) clipped.z);
            Vec3 delta = clipped.subtract(origin);
            double a = delta.cross(edge3).dot(normal) / areaSquared;
            double b = edge1.cross(delta).dot(normal) / areaSquared;
            for (int uv = UV0; uv <= UV0 + 1; uv++) {
                float start = Float.intBitsToFloat(source[uv]);
                double value = start + a * (Float.intBitsToFloat(source[STRIDE + uv]) - start)
                        + b * (Float.intBitsToFloat(source[3 * STRIDE + uv]) - start);
                vertices[offset + uv] = Float.floatToRawIntBits((float) value);
            }
        }
        Vec3 first = position(vertices, 0);
        if (position(vertices, 1).subtract(first).cross(position(vertices, 3).subtract(first)).lengthSqr() > 0) {
            quads.add(new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(),
                    quad.isShade(), quad.hasAmbientOcclusion()));
        }
    }

    private static Vec3 position(int[] vertices, int index) {
        int offset = index * STRIDE + POSITION;
        return new Vec3(Float.intBitsToFloat(vertices[offset]), Float.intBitsToFloat(vertices[offset + 1]),
                Float.intBitsToFloat(vertices[offset + 2]));
    }
}
