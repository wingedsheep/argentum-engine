package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GraveyardPlayRule
import com.wingedsheep.sdk.scripting.GraveyardPlayRule.Mode
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShamansTrance = card("Shaman's Trance") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    val text = "Other players can't play lands or cast spells from their graveyards this turn. You may play lands and cast spells from other players' graveyards this turn as though those cards were in your graveyard."
    oracleText = text

    spell {
        effect = Effects.Pipeline(descriptionOverride = text) {
            run(Effects.ForEachPlayer(
                Player.EachOtherPlayer,
                Effects.GrantStaticAbility(GraveyardPlayRule(Mode.PROHIBIT_OWN), EffectTarget.Controller),
            ))
            run(Effects.GrantStaticAbility(GraveyardPlayRule(Mode.OTHERS_AS_OWN), EffectTarget.Controller))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dfc33a4f-9ec2-4324-82a1-a4b9700572f2.jpg"
        ruling("2004-10-04", "You can cast cards in other graveyards by paying their flashback costs.")
        ruling("2004-10-04", "This effect gives you no permission to activate abilities of cards in those graveyards.")
    }
}
