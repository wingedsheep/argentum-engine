package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val StrengthOfNight = card("Strength of Night") {
    manaCost = "{2}{G}"
    colorIdentity = "BG"
    typeLine = "Instant"
    oracleText = "Kicker {B} (You may pay an additional {B} as you cast this spell.)\n" +
        "Creatures you control get +1/+1 until end of turn. If this spell was kicked, Zombie creatures you " +
        "control get an additional +2/+2 until end of turn."

    keywordAbility(KeywordAbility.kicker("{B}"))

    spell {
        val zombies = GroupFilter(GameObjectFilter.Creature.withSubtype("Zombie").youControl())
        effect = Patterns.Group.modifyStatsForAll(1, 1, GroupFilter.AllCreaturesYouControl) then
            Effects.If(Conditions.WasKicked, Patterns.Group.modifyStatsForAll(2, 2, zombies))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87aab031-4e44-44cd-89a7-6cffc7288cd1.jpg?1783945338"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
