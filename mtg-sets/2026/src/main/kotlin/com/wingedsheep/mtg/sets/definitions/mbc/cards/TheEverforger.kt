package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CommanderDeckRule
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheEverforger = card("The Everforger") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Construct"
    power = 4
    toughness = 5
    oracleText = "Rulebreaker — A deck with this commander can have artifact creature and Equipment cards of any " +
        "color identity and any basic land cards.\n" +
        "Whenever you cast an artifact creature or Equipment spell, you may copy that spell. Do this only " +
        "once each turn. (The copy becomes a token.)"

    commanderDeckRule = CommanderDeckRule(
        offIdentity = GameObjectFilter.BasicLand or GameObjectFilter.ArtifactCreature or
            GameObjectFilter.Any.withSubtype("Equipment")
    )

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.ArtifactCreature or GameObjectFilter.Any.withSubtype("Equipment"))
        optional = true
        effectOncePerTurn = true
        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Chris Seaman"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d1a4c67-630c-42de-b37c-1188451d4b20.jpg?1792741847"
    }
}
