tag @s add hc4_test
tag @s add hc4_blast
function hc4:variant/emboscador
tag @s remove hc4_fullskill
effect give @s minecraft:luck infinite 118 true
data merge entity @s {NoAI:1b,ignited:1b,PersistenceRequired:1b}
