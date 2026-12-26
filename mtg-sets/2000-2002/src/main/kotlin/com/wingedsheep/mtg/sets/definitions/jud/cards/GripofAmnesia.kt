package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GripofAmnesia = card("Grip of Amnesia") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller exiles all cards from their graveyard.\n" +
        "Draw a card."

    spell {
        val spell = target(TargetFilter.SpellOnStack)
        val caster = Player.ControllerOf("target spell", spell)
        effect = Effects.May(
            Effects.Pipeline {
                exile(gather(Zone.GRAVEYARD, caster), owner = caster)
            },
            otherwise = Effects.CounterSpell(),
            decisionMaker = EffectTarget.PlayerRef(caster),
            prompt = "Exile all cards from your graveyard to keep Grip of Amnesia from countering your spell?",
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43dc7e2a-5b9b-4f0f-8b2e-a7c7f847e1f1.jpg"
        ruling("2004-10-04", "The spell’s controller can choose to exile their graveyard even when it is empty.")
    }
}
