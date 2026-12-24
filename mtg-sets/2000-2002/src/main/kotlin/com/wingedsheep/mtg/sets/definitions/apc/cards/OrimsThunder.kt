package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OrimsThunder = card("Orim's Thunder") {
    manaCost = "{2}{W}"
    colorIdentity = "WR"
    typeLine = "Instant"
    oracleText = "Kicker {R} (You may pay an additional {R} as you cast this spell.)\n" +
        "Destroy target artifact or enchantment. If this spell was kicked, it deals damage equal to that " +
        "permanent's mana value to target creature."

    keywordAbility(KeywordAbility.kicker("{R}"))

    spell {
        val permanent = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.Destroy(permanent)

        val destroyed = kickerTarget(TargetFilter.ArtifactOrEnchantment)
        val creature = kickerTarget(TargetFilter.Creature)
        kickerEffect = Effects.StoreNumber("manaValue", DynamicAmounts.manaValueOf(destroyed)) then
            Effects.Destroy(destroyed) then
            Effects.DealDamage(DynamicAmounts.storedNumber("manaValue"), creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d00bf192-4baf-46ba-947b-a22d07635b04.jpg?1783945354"
        ruling("2022-12-08", "If Orim's Thunder is kicked, but the artifact or enchantment is an illegal target as Orim's Thunder tries to resolve, Orim's Thunder won't be able to determine the artifact or enchantment's mana value. No damage will be dealt to the target creature, even if it remained a legal target. If only the creature has become an illegal target, the artifact or enchantment will still be destroyed. (If both targets become illegal, Orim's Thunder won't resolve at all.)")
        ruling("2022-12-08", "If Orim's Thunder is kicked, it's the source of damage dealt to the target creature, not the artifact or enchantment.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
    }
}
