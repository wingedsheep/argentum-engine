package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.LifeChangeCause
import com.wingedsheep.sdk.scripting.ReplaceLifeGainWith
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RainOfGore = card("Rain of Gore") {
    manaCost = "{B}{R}"
    colorIdentity = "BR"
    typeLine = "Enchantment"
    oracleText = "If a spell or ability would cause its controller to gain life, that player loses that much life instead."

    replacementEffect(
        ReplaceLifeGainWith(
            replacementEffect = Effects.LoseLife(
                DynamicAmounts.replacementLifeGainAmount(),
                EffectTarget.PlayerRef(Player.TriggeringPlayer),
            ),
            appliesTo = EventPattern.LifeGainEvent(Player.Each, cause = LifeChangeCause.OwnSpellOrAbility),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Fred Hooper"
        flavorText = "\"Stay indoors, away from what seeps over the thresholds. This is the Demon's work, and only ill can come of it.\"\n" +
            "—Belko, owner of Titan's Keg tavern"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9dd62003-e345-48b6-9f93-fc111924c318.jpg?1783943395"
        ruling("2013-04-15", "This does not apply to life gain caused by combat damage from a creature with lifelink.")
    }
}
