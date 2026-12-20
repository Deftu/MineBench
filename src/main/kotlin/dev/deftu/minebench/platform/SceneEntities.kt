package dev.deftu.minebench.platform

import dev.deftu.minebench.api.EntityHandle
import net.minecraft.server.MinecraftServer
//? if >=1.21 {
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Mob
//?} else {
/*import net.minecraft.entity.Entities
import net.minecraft.world.entity.Entity
import net.minecraft.nbt.CompoundTag
*///?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.EntitySpawnReason
//?} else if >=1.21 {
/*import net.minecraft.resources.ResourceLocation as Identifier
*///?}

class SceneEntity(private val entity: Entity) : EntityHandle {
    override val isAlive: Boolean
        //? if >=1.21 {
        get() = !entity.isRemoved
        //?} else {
        /*get() = !entity.removed
        *///?}

    override fun moveTo(x: Double, y: Double, z: Double, yaw: Float) {
        //? if >=1.21.11 {
        entity.snapTo(x, y, z, yaw, 0f)
        //?} else if >=1.21 {
        /*entity.moveTo(x, y, z, yaw, 0f)
        *///?} else {
        /*entity.updatePositionAndAngles(x, y, z, yaw, 0f)
        *///?}
    }

    override fun remove() {
        //? if >=1.21 {
        entity.discard()
        //?} else {
        /*entity.remove()
        *///?}
    }

    companion object {
        fun spawn(server: MinecraftServer, type: String, x: Double, y: Double, z: Double, yaw: Float): SceneEntity {
            //? if >=1.21 {
            val level = server.overworld()
            val entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(type)).orElseThrow { IllegalArgumentException("Unknown entity type $type") }
            //? if >=1.21.11 {
            val entity = entityType.create(level, EntitySpawnReason.COMMAND) ?: throw IllegalArgumentException("Can't spawn $type")
            //?} else {
            /*val entity = entityType.create(level) ?: throw IllegalArgumentException("Can't spawn $type")
            *///?}
            if (entity is Mob) {
                entity.setNoAi(true)
                entity.setPersistenceRequired()
            }
            entity.isSilent = true
            //?} else {
            /*val level = server.getWorld(0)
            val tag = CompoundTag()
            tag.putString("id", type)
            tag.putByte("NoAI", 1)
            tag.putByte("Silent", 1)
            tag.putByte("PersistenceRequired", 1)
            tag.putByte("Invulnerable", 1)
            val entity = Entities.create(tag, level) ?: throw IllegalArgumentException("Unknown entity type $type")
            *///?}
            val handle = SceneEntity(entity)
            handle.moveTo(x, y, z, yaw)
            //? if >=1.21 {
            level.addFreshEntity(entity)
            //?} else {
            /*level.addEntity(entity)
            *///?}
            return handle
        }
    }
}
