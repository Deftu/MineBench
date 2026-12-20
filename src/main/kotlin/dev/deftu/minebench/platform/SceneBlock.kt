package dev.deftu.minebench.platform

import net.minecraft.server.MinecraftServer
//? if >=1.21 {
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.state.BlockState
//?} else {
/*import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.core.BlockPos
*///?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier
//?} else if >=1.21 {
/*import net.minecraft.resources.ResourceLocation as Identifier
*///?}

class SceneBlock private constructor(private val server: MinecraftServer, private val pos: BlockPos, private val previous: BlockState) {
    fun restore() {
        set(server, pos, previous)
    }

    companion object {
        private const val UPDATE_ALL = 3

        fun place(server: MinecraftServer, x: Int, y: Int, z: Int, id: String): SceneBlock {
            val pos = BlockPos(x, y, z)
            //? if >=1.21 {
            val block = BuiltInRegistries.BLOCK.getOptional(Identifier.parse(id)).orElseThrow { IllegalArgumentException("Unknown block $id") }
            val state = block.defaultBlockState()
            val previous = server.overworld().getBlockState(pos)
            //?} else {
            /*val block: Block = Block.byKey(id) ?: throw IllegalArgumentException("Unknown block $id")
            val state = block.defaultState()
            val previous = server.getWorld(0).getBlockState(pos)
            *///?}
            set(server, pos, state)
            return SceneBlock(server, pos, previous)
        }

        private fun set(server: MinecraftServer, pos: BlockPos, state: BlockState) {
            //? if >=1.21 {
            server.overworld().setBlock(pos, state, UPDATE_ALL)
            //?} else {
            /*server.getWorld(0).setBlockState(pos, state, UPDATE_ALL)
            *///?}
        }
    }
}
