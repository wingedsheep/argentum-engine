package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DelayedBlastFireball = card("Delayed Blast Fireball") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Delayed Blast Fireball deals 2 damage to each opponent and each creature they control. If this " +
        "spell was cast from exile, it deals 5 damage to each opponent and each creature they control " +
        "instead.\n" +
        "Foretell {4}{R}{R} (During your turn, you may pay {2} and exile this card from your hand face " +
        "down. Cast it on a later turn for its foretell cost.)"

    spell {
        effect = Effects.If(Conditions.WasCastFromZone(Zone.EXILE), Effects.DealDamage(5, EffectTarget.PlayerRef(Player.EachOpponent)) then Patterns.Group.dealDamageToAll(5, GroupFilter.AllCreaturesOpponentsControl), Effects.DealDamage(2, EffectTarget.PlayerRef(Player.EachOpponent)) then Patterns.Group.dealDamageToAll(2, GroupFilter.AllCreaturesOpponentsControl))
    }

    keywordAbility(KeywordAbility.foretell("{4}{R}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "630"
        artist = "Andreas Zafiratos"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/400c76c6-f677-4e7e-87ad-2e526d4b498a.jpg?1783922530"
        ruling("2022-06-10", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you're taking the action, no other player can respond by trying to remove the card from your hand.")
        ruling("2022-06-10", "Delayed Blast Fireball deals 5 damage if it was cast from exile for any reason; it doesn't have to be from its foretell ability.")
        ruling("2022-06-10", "If you're casting a foretold card from exile for its foretell cost, you can't choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2022-06-10", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player's turn. In most cases, if you foretell a card that isn't an instant (or doesn't have flash), you'll have to wait until your next turn to cast it.")
    }
}
