package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val EllynHarbreezeBusybody = card("Ellyn Harbreeze, Busybody") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Peasant"
    power = 2
    toughness = 4
    oracleText = "{T}: Look at the top X cards of your library, where X is the number of tokens you created this " +
        "turn. Put one of those cards into your hand and the rest on the bottom of your library in a " +
        "random order.\n" +
        "Choose a Background (You can have a Background as a second commander.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val seen = gather(CardSource.TopOfLibrary(DynamicAmounts.tokensCreatedThisTurn(), Player.You))
            val (picked, rest) = chooseExactlySplit(1, seen)
            toHand(picked)
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    keywordAbility(KeywordAbility.chooseABackground())

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a038dbc9-0da1-4e65-9369-45c614f285f8.jpg?1783922815"
        ruling("2022-06-10", "If a card refers to a commander creature you own, a Background won't usually be counted or included for that effect. If another spell or ability causes your Background to become a creature, however, it will be included. Any effect that refers to your commander or a commander you own or control without specifying creature will apply to a Background that is your commander, as appropriate.")
        ruling("2022-06-10", "If an effect creates a copy of a permanent spell, that spell becomes a token on the battlefield under your control, but that token has not been \"created.\" It won't count for Ellyn's ability.")
        ruling("2022-06-10", "Ellyn's ability counts all tokens you created that turn prior to the ability resolving, including both noncreature and creature tokens. It doesn't matter if those tokens are still on the battlefield or under your control.")
        ruling("2022-06-10", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
        ruling("2022-06-10", "Choose a Background is a variant of the partner ability. You may have two commanders if one of them is a legendary creature with the choose a background ability and the other is a legendary Background enchantment. Backgrounds and cards with choose a Background do not interact with cards which have any other partner ability.")
        ruling("2022-06-10", " If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2022-06-10", "You can choose two commanders that are the same color or colors.")
        ruling("2022-06-10", "If your commander loses the choose a Background ability or stops being a Background during the game, as appropriate, it is still your commander.")
        ruling("2022-06-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2022-06-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2022-06-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined (although your Background won't usually be a creature anyway).")
        ruling("2022-06-10", "If you control a Background that grants an ability to commander creatures you own, and you own more than one commander creature, each of them will have that ability.")
    }
}
