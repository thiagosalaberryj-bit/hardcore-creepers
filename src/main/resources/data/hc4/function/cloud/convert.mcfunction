tag @s add hc4_cloud
# Keep the age since detonation so the expanding smoke and effects stay in sync.
$data merge entity @s {Duration:$(duration),WaitTime:0,Radius:$(range).0f,RadiusOnUse:0.0f,RadiusPerTick:0.0f,DurationOnUse:0,ReapplicationDelay:20,potion_contents:{custom_effects:[]}}
data remove entity @s potion_contents.custom_effects
data remove entity @s effects
