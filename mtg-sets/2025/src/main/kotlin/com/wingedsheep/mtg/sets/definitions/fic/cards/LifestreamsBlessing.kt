package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player

val LifestreamsBlessing = card("Lifestream's Blessing") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Draw X cards, where X is the greatest power among creatures you controlled as you cast this " +
        "spell. If this spell was cast from exile, you gain twice X life.\n" +
        "Foretell {4}{G} (During your turn, you may pay {2} and exile this card from your hand face down. " +
        "Cast it on a later turn for its foretell cost.)"

    spell {
        captureAtCast("greatestPower", DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).maxPower())
        val x = DynamicAmounts.capturedAtCast("greatestPower")
        effect = Effects.DrawCards(x) then Effects.If(Conditions.WasCastFromZone(Zone.EXILE), Effects.GainLife(x * 2))
    }

    keywordAbility(KeywordAbility.foretell("{4}{G}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Kotakan"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48b4101b-3428-4b6b-818a-6097a093e9b5.jpg?1783906352"
        ruling("2025-06-06", "The value of X is determined only once, as you cast Lifestream's Blessing. It doesn't matter what happens to your creatures after this; the value of X won't change.")
        ruling("2025-06-06", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player's turn. In most cases, if you foretell a card that isn't an instant, you'll have to wait until your next turn to cast it.")
        ruling("2025-06-06", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you're taking the action, no other player can respond by trying to remove the card from your hand.")
        ruling("2025-06-06", "If you're casting a foretold card from exile for its foretell cost, you can't choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
    }
}
