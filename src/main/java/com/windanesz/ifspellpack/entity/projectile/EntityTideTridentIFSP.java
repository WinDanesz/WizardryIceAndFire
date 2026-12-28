package com.windanesz.ifspellpack.entity.projectile;

import com.github.alexthe666.iceandfire.entity.EntityGorgon;
import com.github.alexthe666.iceandfire.entity.EntityHydra;
import com.github.alexthe666.iceandfire.entity.EntitySeaSerpent;
import com.github.alexthe666.iceandfire.entity.EntityTideTrident;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/** The trident thrown by the Serpent Slayer spell: it vanishes after landing and hits sea monsters harder. */
public class EntityTideTridentIFSP extends EntityTideTrident {

	private static final int MAX_TIME_IN_GROUND = 100;

	private float damageMultiplier = 1f;
	private int burnDuration;

	public EntityTideTridentIFSP(World world) {
		super(world);
	}

	public EntityTideTridentIFSP(World world, double x, double y, double z) {
		super(world, x, y, z);
	}

	public EntityTideTridentIFSP(World world, EntityLivingBase shooter) {
		super(world, shooter);
	}

	public void setDamageMultiplier(float damageMultiplier) {
		this.damageMultiplier = damageMultiplier;
	}

	public void setBurnDuration(int burnDuration) {
		this.burnDuration = burnDuration;
	}

	@Override
	public void onUpdate() {
		if (!this.world.isRemote && this.timeInGround >= MAX_TIME_IN_GROUND) {
			this.setDead();
			return;
		}
		super.onUpdate();
	}

	@Override
	protected void onHit(RayTraceResult result) {
		Entity entity = result.entityHit;
		if (!this.noClip && (entity instanceof EntityHydra || entity instanceof EntityGorgon || entity instanceof EntitySeaSerpent)) {
			this.setDamage(this.getDamage() * this.damageMultiplier);
			entity.setFire(this.burnDuration);
		}
		super.onHit(result);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound compound) {
		super.writeEntityToNBT(compound);
		compound.setFloat("DamageMultiplier", this.damageMultiplier);
		compound.setInteger("BurnDuration", this.burnDuration);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound compound) {
		super.readEntityFromNBT(compound);
		this.damageMultiplier = compound.hasKey("DamageMultiplier") ? compound.getFloat("DamageMultiplier") : 1f;
		this.burnDuration = compound.getInteger("BurnDuration");
	}
}
