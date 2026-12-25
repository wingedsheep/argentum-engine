package com.wingedsheep.mtg.sets.definitions.khc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val EtherealValkyrie = card("Ethereal Valkyrie") {
    manaCost = "{4}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Spirit Angel"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature enters or attacks, draw a card, then exile a card from your hand face " +
        "down. It becomes foretold. Its foretell cost is its mana cost reduced by {2}. (On a later turn, " +
        "you may cast it for its foretell cost, even if this creature has left the battlefield.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.DrawCards(1) then Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val chosen = chooseExactly(1, from = hand, prompt = "Choose a card to exile face down")
            exile(chosen, faceDown = FaceDownMode.HIDDEN)
            run(Effects.GrantMayPlayFromExile(
                from = chosen, expiry = MayPlayExpiry.Permanent, nonLandOnly = true,
                foretellCostReduction = 2,
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/552912bf-4085-49ad-902f-5c41540df97a.jpg?1783928335"
        ruling("2021-02-05", "If the card you exile has foretell, it will have two foretell costs, the one printed on it and the one given to it by Ethereal Valkyrie. You may cast that card for either of its foretell costs.")
        ruling("2021-02-05", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player’s turn. In most cases, if you foretell a card that isn’t an instant (or doesn’t have flash), you’ll have to wait until your next turn to cast it.")
        ruling("2021-02-05", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you’re taking the action, no other player can respond by trying to remove the card from your hand.")
        ruling("2021-02-05", "Because the card in exile becomes foretold, you can look at it in exile. (Most effects that have you exile a card face down don’t allow you to look at the card in exile.)")
        ruling("2021-02-05", "If you foretell a modal double-faced card, the foretell cost will be based on the mana cost of the face you cast from exile. For example, if you foretell Kolvori, God of Kinship/The Ringhart Crest, you could cast Kolvori by paying {G}{G} or The Ringhart Crest by paying {G} on a future turn. If you foretell a modal double-faced card whose front face is a nonland face but whose back face is a land face, you can’t play that card as a land.")
        ruling("2021-02-05", "If you’re casting a foretold card from exile for its foretell cost, you can’t choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2021-02-05", "The reduction of the foretell cost applies only to generic mana in the foretell cost. It can’t reduce requirements of specific colors of mana. For example, if you foretell a card in your hand with mana cost {1}{G}{G}, its foretell cost will be {G}{G}.")
        ruling("2021-02-05", "Although the card you exile becomes foretold, you did not foretell it. An ability that triggers whenever you foretell a card will not trigger.")
    }
}
