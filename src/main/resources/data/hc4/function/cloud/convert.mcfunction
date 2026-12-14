tag @s add hc4_cloud
$data merge entity @s {Age:0,Duration:$(duration),WaitTime:0,Radius:$(range).0f,RadiusOnUse:0.0f,RadiusPerTick:0.0f,DurationOnUse:0,ReapplicationDelay:20,potion_contents:{custom_effects:[]}}
data remove entity @s potion_contents.custom_effects
data remove entity @s effects
function hc4:cloud/pulse with storage hc4:variant_profiles abilities.corruptor
