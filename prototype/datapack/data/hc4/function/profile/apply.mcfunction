attribute @s minecraft:generic.max_health modifier remove improvedmobs:attribute_modifiers
attribute @s minecraft:generic.movement_speed modifier remove improvedmobs:attribute_modifiers
attribute @s minecraft:generic.follow_range modifier remove improvedmobs:attribute_modifiers
attribute @s minecraft:generic.scale modifier remove improvedmobs:attribute_modifiers
attribute @s minecraft:generic.knockback_resistance modifier remove improvedmobs:attribute_modifiers
$attribute @s minecraft:generic.max_health base set $(maxHealth)
$attribute @s minecraft:generic.movement_speed base set $(movementSpeed)
$attribute @s minecraft:generic.follow_range base set $(followRange)
$attribute @s minecraft:generic.scale base set $(scale)
$attribute @s minecraft:generic.knockback_resistance base set $(knockbackResistance)
$data merge entity @s {Fuse:$(fuseTicks)s,ExplosionRadius:$(baseExplosionPower)b}
$scoreboard players set @s hc5.base $(damagePercent)
scoreboard players operation @s hc5.profile = #profile_revision hc4.sys
