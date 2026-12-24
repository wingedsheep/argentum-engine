package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReaverTitan = card("Reaver Titan") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 10
    toughness = 10
    oracleText = "Void Shields — Protection from mana value 3 or less\n" +
        "Gatling Blaster — Whenever this Vehicle attacks, it deals 5 damage to each opponent.\n" +
        "Crew 4 (Tap any number of creatures you control with total power 4 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.ManaValue(ComparisonOperator.LTE, 3)))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.DealDamage(5, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    keywordAbility(KeywordAbility.crew(4))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "163★"
        artist = "Philip Helliwell"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/494556e9-06e7-40fd-b967-cd2631b5b91a.jpg?1783920815"
        ruling("2022-10-07", "The protection ability means the following: - Reaver Titan can't be blocked by creatures with mana value 3 or less. - Reaver Titan can't be enchanted by Auras with mana value 3 or less. It also can't be equipped by Equipment with mana value 3 or less. - Reaver Titan can't be targeted by spells with mana value 3 or less. It also can't be targeted by abilities from sources with mana value 3 or less. - All damage that would be dealt to Reaver Titan by sources with mana value 3 or less is prevented.")
        ruling("2022-10-07", "While a spell with X in its cost is on the stack, its mana value takes the chosen value of X into account. Reaver Titan can be chosen as a target for a Light Up the Night (which has mana cost {X}{R}) if X is 3 or greater, for example, but it can't be chosen as a target for a Light Up the Night if X is 2, 1, or 0.")
    }
}
