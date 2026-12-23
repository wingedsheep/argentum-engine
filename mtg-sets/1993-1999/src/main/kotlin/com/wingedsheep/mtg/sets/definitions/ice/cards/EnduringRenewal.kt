package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayWithHandRevealed
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EnduringRenewal = card("Enduring Renewal") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Play with your hand revealed.\n" +
        "If you would draw a card, reveal the top card of your library instead. If it's a creature card, " +
        "put it into your graveyard. Otherwise, draw a card.\n" +
        "Whenever a creature is put into your graveyard from the battlefield, return it to your hand."

    staticAbility {
        ability = PlayWithHandRevealed
    }

    replacementEffect(
        ReplaceDrawWith(
            replacementEffect = Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1))
                reveal(top)
                ifNotEmpty(top, filter = GameObjectFilter.Creature) {
                    toGraveyard(top)
                } orElse {
                    run(Effects.DrawCards(1))
                }
            }
        )
    )

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.ownedByYou()).dies()
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.HAND, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Harold McNeill"
        flavorText = "That which lasts longest serves best."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be77edac-9a8b-4b7f-a859-27df76b10aa6.jpg?1783947526"
        ruling("2006-09-25", "Unless something weird happens, the card you draw as a result of the second ability will be the card you revealed.")
        ruling("2006-09-25", "If, after the last ability triggers, the creature card is removed from your graveyard in response, it won’t be returned to your hand.")
        ruling("2006-07-15", "The last ability is now a triggered ability, not a replacement effect. That means your opponent has the opportunity to remove the card from your graveyard while the triggered ability is still on the stack.")
        ruling("2004-10-04", "Enduring Renewal only affects creature cards that are “drawn”. It doesn’t affect cards that are put into your hand from your library, or from anywhere else.")
        ruling("2004-10-04", "If the creature is only a creature due to an effect, it still goes to your hand. This includes any way to animate a card.")
        ruling("2004-10-04", "Token creatures cease to exist if they leave the battlefield, so this effect will not let you get them in your hand.")
    }
}
