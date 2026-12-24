package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RiverSong = card("River Song") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Time Lord Rogue"
    power = 2
    toughness = 2
    oracleText = "Meet in Reverse — You draw cards from the bottom of your library rather than the top.\n" +
        "Spoilers — Whenever an opponent scries, surveils, or searches their library, put a +1/+1 counter " +
        "on River Song. Then River Song deals damage to that player equal to its power."

    flags(AbilityFlag.DRAW_FROM_BOTTOM)

    triggeredAbility {
        trigger = Triggers.or(Triggers.anOpponent.scriesOrSurveils(), Triggers.anOpponent.searchesLibrary())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.Self), EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "152"
        artist = "John Di Giovanni"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1efb084-d2a0-44c4-a89d-6445156bb298.jpg?1783914625"
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Drawing cards from the bottom of your library is exactly the same as drawing from the top, except that you take the bottom card of your library and put it into your hand.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "River Song's first ability applies to all cards you draw while it is on the battlefield, not just the card you draw for your turn.")
    }
}
