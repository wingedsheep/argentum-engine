package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KnightPaladin = card("Knight Paladin") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Rapid-fire Battle Cannon — When this Vehicle enters, it deals 4 damage to each opponent.\n" +
        "Crew 1 (Tap any number of creatures you control with total power 1 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DealDamage(4, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    keywordAbility(KeywordAbility.crew(1))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "160"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/951cff7b-2b17-4903-be92-b9c066adfc83.jpg?1783920816"
    }
}
