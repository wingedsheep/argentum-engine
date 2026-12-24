package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val DurnanOfTheYawningPortal = card("Durnan of the Yawning Portal") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "Whenever Durnan attacks, look at the top four cards of your library. You may exile a creature " +
        "card from among them. Put the rest on the bottom of your library in any order. For as long as " +
        "that card remains exiled, you may cast it. That spell has undaunted. (It costs {1} less to cast " +
        "for each opponent.)\n" +
        "Choose a Background (You can have a Background as a second commander.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val (creature, rest) = chooseUpToSplit(1, gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(4), Player.You)), filter = GameObjectFilter.Creature)
            val exiled = moveTracked(creature, CardDestination.ToZone(Zone.EXILE))
            toLibraryBottom(rest)
            run(Effects.GrantMayPlayFromExile(exiled, MayPlayExpiry.Permanent, nonLandOnly = true, grantsUndaunted = true))
        }
    }

    keywordAbility(KeywordAbility.chooseABackground())

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "635"
        artist = "David Gaillet"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/2347c1fd-9a7d-470b-9e8e-d75b6a5b7f23.jpg?1783922527"
        ruling("2022-06-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2022-06-10", "You must still pay all costs (as modified by the undaunted ability) and follow all normal timing rules when casting a spell this way.")
        ruling("2022-06-10", "If you control a Background that grants an ability to commander creatures you own, and you own more than one commander creature, each of them will have that ability.")
        ruling("2022-06-10", "Causing an opponent to lose the game after you've announced that you're casting a spell with undaunted and determined its total cost won't cause you to have to pay more mana.")
        ruling("2022-06-10", "Choose a Background is a variant of the partner ability. You may have two commanders if one of them is a legendary creature with the choose a background ability and the other is a legendary Background enchantment. Backgrounds and cards with choose a Background do not interact with cards which have any other partner ability.")
        ruling("2022-06-10", "Effects that reduce what you pay to cast a spell don't affect its mana value.")
        ruling("2022-06-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2022-06-10", "If your commander loses the choose a Background ability or stops being a Background during the game, as appropriate, it is still your commander.")
        ruling("2022-06-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2022-06-10", "You can choose two commanders that are the same color or colors.")
        ruling("2022-06-10", "If a card refers to a commander creature you own, a Background won't usually be counted or included for that effect. If another spell or ability causes your Background to become a creature, however, it will be included. Any effect that refers to your commander or a commander you own or control without specifying creature will apply to a Background that is your commander, as appropriate.")
        ruling("2022-06-10", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders’ combined color identities.")
        ruling("2022-06-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won’t have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined (although your Background won’t usually be a creature anyway).")
    }
}
