execute if data storage hc5core:balance {profile:"vanilla"} run attribute @s minecraft:generic.max_health base set 20
execute if data storage hc5core:balance {profile:"advanced"} run attribute @s minecraft:generic.max_health base set 40
execute unless data storage hc5core:balance {profile:"vanilla"} unless data storage hc5core:balance {profile:"advanced"} run attribute @s minecraft:generic.max_health base set 60
item replace entity @s armor.head with minecraft:netherite_helmet[minecraft:enchantments={levels:{"minecraft:protection":4}}]
item replace entity @s armor.chest with minecraft:netherite_chestplate[minecraft:enchantments={levels:{"minecraft:protection":4}}]
item replace entity @s armor.legs with minecraft:netherite_leggings[minecraft:enchantments={levels:{"minecraft:protection":4}}]
item replace entity @s armor.feet with minecraft:netherite_boots[minecraft:enchantments={levels:{"minecraft:protection":4}}]
give @s minecraft:bow[minecraft:enchantments={levels:{"minecraft:power":5}}]
give @s minecraft:arrow 64
give @s minecraft:netherite_sword[minecraft:enchantments={levels:{"minecraft:sharpness":5}}]
give @s minecraft:shield
give @s minecraft:golden_apple 8
effect give @s minecraft:instant_health 1 10 true
tellraw @s {"translate":"hc5core.lab.kit","color":"green"}
attribute @s minecraft:generic.max_health get
