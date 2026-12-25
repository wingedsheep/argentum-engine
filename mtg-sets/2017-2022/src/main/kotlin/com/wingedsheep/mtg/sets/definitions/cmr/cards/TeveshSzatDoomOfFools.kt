package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val TeveshSzatDoomOfFools = card("Tevesh Szat, Doom of Fools") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Planeswalker — Szat"
    oracleText = "+2: Create two 0/1 black Thrull creature tokens.\n" +
        "+1: You may sacrifice another creature or planeswalker. If you do, draw two cards, then draw " +
        "another card if the sacrificed permanent was a commander.\n" +
        "−10: Gain control of all commanders. Put all commanders from the command zone onto the " +
        "battlefield under your control.\n" +
        "Tevesh Szat, Doom of Fools can be your commander.\n" +
        "Partner"

    keywordAbility(KeywordAbility.partner())

    startingLoyalty = 4

    loyaltyAbility(2) {
        effect = Effects.CreateToken(
            power = 0, toughness = 1,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Thrull"),
            count = 2,
            imageUri = "https://cards.scryfall.io/normal/front/b/9/b9f3042b-784c-4006-9bf1-60a323e60c5c.jpg?1783928591"
        )
    }

    loyaltyAbility(1) {
        effect = Effects.Pipeline {
            val options = gather(GameObjectFilter.CreatureOrPlaneswalker, Player.You, excludeSelf = true)
            val chosen = chooseUpTo(1, from = options, prompt = "Sacrifice a creature or planeswalker?", useTargetingUI = true)
            val commander = filter(chosen, GameObjectFilter.Permanent.commander())
            ifNotEmpty(chosen) {
                sacrifice(chosen)
                run(Effects.DrawCards(2))
                ifNotEmpty(commander) { run(Effects.DrawCards(1)) }
            }
        }
    }

    loyaltyAbility(-10) {
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.commander())) { Effects.GainControl(it) } then
            Effects.Pipeline {
                val commanders = gather(Zone.COMMAND, Player.Each, GameObjectFilter.Any.commander())
                move(commanders, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "153"
        artist = "Livia Prima"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f244716-78ab-46f5-b6e9-fc1e6db28052.jpg?1783928825"
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2020-11-10", "For the second ability of Tevesh Szat, Doom of Fools, you choose whether to sacrifice anything and what to sacrifice as the ability resolves.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "If you leave the game, each commander you gained control of is returned to its previous controller's control. Each commander that entered the battlefield under your control is exiled (from there, its owner may return it to the command zone).")
        ruling("2020-11-10", "As the third ability is resolving, you'll gain control of all commanders that were already on the battlefield before the commanders from the command zone enter the battlefield under your control.")
    }
}
