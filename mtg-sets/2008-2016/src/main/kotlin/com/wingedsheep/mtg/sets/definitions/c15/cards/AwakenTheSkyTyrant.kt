package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AwakenTheSkyTyrant = card("Awaken the Sky Tyrant") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When a source an opponent controls deals damage to you, sacrifice this enchantment. If you do, " +
        "create a 5/5 red Dragon creature token with flying."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.opponentControls()).dealsDamage(Recipient.You)
        effect = Effects.IfYouDo(
            action = Effects.SacrificeTarget(EffectTarget.Self),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
            then = Effects.CreateToken(
                power = 5, toughness = 5,
                colors = setOf(Color.RED),
                creatureTypes = setOf("Dragon"),
                keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/e/2/e290b7f1-1598-4581-96b1-f57419ec408e.jpg?1783938021",
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Adam Paquette"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c3d57d1-1031-45e0-97d1-8e8e3e6ab516.jpg?1783938111"
        ruling("2015-11-04", "Awaken the Sky Tyrant will trigger once for each source an opponent controls that deals damage to you, but you can sacrifice it only once.")
        ruling("2015-11-04", "If Awaken the Sky Tyrant isn’t on the battlefield as its ability resolves, you can’t sacrifice it. You won’t get the Dragon in that case.")
    }
}
