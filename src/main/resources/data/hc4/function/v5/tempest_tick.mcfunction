execute unless score @s hc5.fuse matches 0..60 run scoreboard players set @s hc5.fuse 0
execute unless score @s hc5.trail matches 0.. run scoreboard players set @s hc5.trail 0
execute if score @s hc5.trail matches 1.. run scoreboard players remove @s hc5.trail 1
execute if score @s hc5.fuse matches 1.. unless function hc4:v5/target_continue unless entity @s[nbt={ignited:1b}] run scoreboard players set @s hc5.fuse 0
execute if score @s hc5.fuse matches 0 if function hc4:v5/target_close run scoreboard players set @s hc5.fuse 1
execute if score @s hc5.fuse matches 0 if entity @s[nbt={ignited:1b}] run scoreboard players set @s hc5.fuse 1
execute if score @s hc5.fuse matches 1 run function hc4:v5/bolt_fake
execute if score @s hc5.fuse matches 13 run function hc4:v5/bolt_fake
execute if score @s hc5.fuse matches 25 run function hc4:v5/bolt_fake
execute if score @s hc5.fuse matches 37 run function hc4:v5/bolt_fake
execute if score @s hc5.fuse matches 49 run function hc4:v5/bolt_fake
execute if score @s hc5.fuse matches 1..59 run scoreboard players add @s hc5.fuse 1
execute if score @s hc5.fuse matches 0 if score @s hc5.trail matches 0 if entity @a[distance=..32,gamemode=survival] run function hc4:v5/trail_fake
