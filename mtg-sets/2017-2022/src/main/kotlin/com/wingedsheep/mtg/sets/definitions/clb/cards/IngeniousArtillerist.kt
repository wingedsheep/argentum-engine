package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IngeniousArtillerist = card("Ingenious Artillerist") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Artificer"
    power = 3
    toughness = 1
    oracleText = "Whenever one or more artifacts you control enter, this creature deals that much damage to each " +
        "opponent."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Artifact.youControl()).enter()
        effect = Effects.DealDamage(CollectionSlot.TriggerCaptured.count, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "182"
        artist = "Gaboleps"
        flavorText = "\"Sure, you can help me calibrate the aiming mechanism. Stand over there.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d8dd6c3-3699-4dd1-a019-fdb569eaf722.jpg?1783922736"
    }
}
