execute at @e[type=minecraft:creeper,tag=hc4_demoledor,tag=hc5_ready,tag=!hc4_blast,nbt={DeathTime:0s},sort=nearest,limit=1,distance=..20] run playsound minecraft:entity.warden.heartbeat hostile @s ~ ~ ~ 1.5 0.7
execute if score #tier hc4.sys matches 1 run scoreboard players set @s hc5.heart 40
execute if score #tier hc4.sys matches 2 run scoreboard players set @s hc5.heart 30
execute if score #tier hc4.sys matches 3 run scoreboard players set @s hc5.heart 20
execute if score #tier hc4.sys matches 4 run scoreboard players set @s hc5.heart 10
