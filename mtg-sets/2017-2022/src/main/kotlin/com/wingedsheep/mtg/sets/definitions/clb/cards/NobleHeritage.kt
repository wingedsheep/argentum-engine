package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NobleHeritage = card("Noble Heritage") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Enchantment — Background"
    oracleText = "Commander creatures you own have \"When this creature enters and at the beginning of your upkeep, " +
        "each player may put two +1/+1 counters on a creature they control. For each opponent who does, " +
        "you gain protection from that player until your next turn.\" (You can't be targeted, dealt damage, " +
        "or enchanted by anything controlled by that player.)"

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.or(Triggers.self.enters(), Triggers.you.beginningOf(Step.UPKEEP)),
                effect = Effects.Pipeline {
                    val controller = storePlayer()
                    val accepted = collectFrom(Player.Each) {
                        val recipient = chooseUpTo(
                            1, gather(GameObjectFilter.Creature.youControl()), useTargetingUI = true
                        )
                        ifThen(whenMatches(recipient)) {
                            run(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, recipient.asTarget))
                        }
                        storePlayer(onlyIf = whenMatches(recipient))
                    }
                    run(Effects.ForEachInCollection(
                        exclude(accepted, controller),
                        Effects.GrantPlayerProtection(fromPlayer = EffectTarget.IterationEntity)
                    ))
                }
            ),
            filter = GroupFilter(GameObjectFilter.Creature.commander().ownedByYou())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Dallas Williams"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e49fd5a-6893-4a06-b835-4bf611c9ada1.jpg?1783922806"
        ruling("2022-06-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2022-06-10", "Choose a Background is a variant of the partner ability. You may have two commanders if one of them is a legendary creature with the choose a background ability and the other is a legendary Background enchantment. Backgrounds and cards with choose a Background do not interact with cards which have any other partner ability.")
        ruling("2022-06-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won’t have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined (although your Background won’t usually be a creature anyway).")
        ruling("2022-06-10", "If your commander loses the choose a Background ability or stops being a Background during the game, as appropriate, it is still your commander.")
        ruling("2022-06-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2022-06-10", "If you control a Background that grants an ability to commander creatures you own, and you own more than one commander creature, each of them will have that ability.")
        ruling("2022-06-10", "Although you'll have protection from players who take advantage of your generous offer, permanents you control will not.")
        ruling("2022-06-10", "Creatures can still attack you even if you have protection from their controller, although any damage they would deal to you will be prevented.")
        ruling("2022-06-10", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders’ combined color identities.")
        ruling("2022-06-10", "You can choose two commanders that are the same color or colors.")
        ruling("2022-06-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2022-06-10", "Protection from a player means that you have protection from each object controlled by that player. If an object has no controller (such as a card in a graveyard), its owner is considered its controller for this purpose.")
        ruling("2022-06-10", "If a card refers to a commander creature you own, a Background won't usually be counted or included for that effect. If another spell or ability causes your Background to become a creature, however, it will be included. Any effect that refers to your commander or a commander you own or control without specifying creature will apply to a Background that is your commander, as appropriate.")
    }
}
