scoreboard players set #lab hc4.sys 1
function hc4:desactivar
difficulty hard
gamerule doMobSpawning false
gamerule keepInventory true
gamerule naturalRegeneration false
gamerule mobGriefing false
gamerule doImmediateRespawn false
scoreboard players set #override hc4.sys 0
function hc4:prob/update_difficulty
tellraw @s {"text":"Laboratorio preparado. Explosiones conservan dano a jugadores, no al terreno. Solo en mundo de pruebas.","color":"green"}
function hc4:lab/menu
