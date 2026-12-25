package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Cybermat = card("Cybermat") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Robot"
    power = 2
    toughness = 1
    oracleText = "Skulk (This creature can't be blocked by creatures with greater power.)\n" +
        "Whenever this creature attacks and isn't blocked, it gets +X/+0 until end of turn, where X is the " +
        "number of attacking artifact creatures."

    keywords(Keyword.SKULK)

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        effect = Effects.ModifyStats(DynamicAmounts.battlefield(Player.You, GameObjectFilter.ArtifactCreature.attacking()).count(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "175"
        artist = "Anton Solovianchyk"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db625a36-5b87-4ddd-8c9e-0969ff8e6488.jpg?1783914616"
    }
}
