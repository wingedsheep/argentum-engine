package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.references.Player

val GarlandRoyalKidnapper = card("Garland, Royal Kidnapper") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Knight"
    power = 3
    toughness = 4
    oracleText = "When Garland enters, target opponent becomes the monarch.\n" +
        "Whenever an opponent becomes the monarch, gain control of target creature that player controls " +
        "for as long as they're the monarch.\n" +
        "Creatures you control but don't own get +2/+2 and can't be sacrificed."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Opponent)
        effect = Effects.BecomeMonarch(t)
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.becomesTheMonarch()
        val t = target(TargetFilter(GameObjectFilter.Creature.controlledByTriggeringPlayer()))
        effect = Effects.GainControl(t, Duration.WhilePlayerHasDesignation(Player.TriggeringPlayer, PlayerDesignation.MONARCH))
    }

    val stolen = GroupFilter(GameObjectFilter.Creature.withControllerPredicate(
                ControllerPredicate.And(listOf(
                    ControllerPredicate.ControlledByYou,
                    ControllerPredicate.Not(ControllerPredicate.OwnedByYou)
                ))
            ))

    staticAbility {
        ability = ModifyStats(2, 2, stolen)
    }

    staticAbility {
        ability = CantBeSacrificed(stolen)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "442"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b81c3f08-9319-4265-a75b-5b12b09aba89.jpg?1783904658"
        ruling("2025-10-02", "While Garland is on the battlefield, creatures you control but don't own can't be sacrificed for any reason. If an effect instructs you to sacrifice one of them, you can't and it remains on the battlefield. You also can't sacrifice one of them to pay a cost that requires you to sacrifice a creature.")
        ruling("2025-10-02", "If an effect instructs you to sacrifice a creature and you control any creatures other than ones you control but don't own, you must sacrifice one of those other creatures. You can't try to sacrifice a creature you control but don't own.")
        ruling("2025-10-02", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2025-10-02", "The game starts with no monarch. As a player becomes the monarch, the current monarch (if any) ceases being the monarch. There is never more than one monarch at a time.")
        ruling("2025-10-02", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2025-10-02", "The owner of a token is the player who created that token or, in the case of a resolving copy of a permanent spell that became a token, the player who controlled that spell as it resolved.")
        ruling("2025-10-02", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2025-10-02", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2025-10-02", "While Garland's second ability is on the stack, if that opponent stops being the monarch before it resolves, you won't gain control of the target creature at all.")
    }
}
