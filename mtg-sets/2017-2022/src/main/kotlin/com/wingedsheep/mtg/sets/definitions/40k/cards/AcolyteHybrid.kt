package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AcolyteHybrid = card("Acolyte Hybrid") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Tyranid Human"
    power = 2
    toughness = 2
    oracleText = "Heavy Rock Cutter — Whenever this creature attacks, destroy up to one target artifact. If an " +
        "artifact is destroyed this way, its controller draws a card."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Artifact, optional = true)
        effect = Effects.IfYouDo(Effects.Destroy(t), Effects.DrawCards(1, EffectTarget.TargetController), successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.DESTROYED))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Slawomir Maniak"
        flavorText = "Too obviously xenos in form to blend into human society, the acolytes haunt the dark places beneath industrial sprawls."
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b229697e-b6ff-450b-8020-45c454da9b3e.jpg?1783920895"
        ruling("2022-10-07", "If the target artifact has indestructible, it isn't destroyed this way and you won't draw a card. If it is destroyed but put into a zone other than a graveyard, you'll draw a card.")
    }
}
