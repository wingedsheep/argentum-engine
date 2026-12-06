package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kazuul, Tyrant of the Cliffs — Worldwake #84 (canonical printing)
 * {3}{R}{R} · Legendary Creature — Ogre Warrior 5/4
 *
 * Whenever a creature an opponent controls attacks, if you're the defending player, create a 3/3
 * red Ogre creature token unless that creature's controller pays {3}.
 *
 * Fires once per attacking creature (the attacker is the triggering entity). The intervening-if
 * reads `Player.DefendingPlayer`, which resolves to *that attacker's* defending player — the
 * player it attacks, or the controller/protector of the planeswalker or battle it attacks — so in
 * multiplayer a creature attacking someone else doesn't trigger it. The payer is the attacking
 * creature's controller; the token goes to Kazuul's controller.
 */
val KazuulTyrantOfTheCliffs = card("Kazuul, Tyrant of the Cliffs") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Ogre Warrior"
    oracleText = "Whenever a creature an opponent controls attacks, if you're the defending player, " +
        "create a 3/3 red Ogre creature token unless that creature's controller pays {3}."
    power = 5
    toughness = 4

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).attacks()
        interveningIf = Conditions.PlayerIs(Player.You, Player.DefendingPlayer)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{3}"),
            suffer = Effects.CreateToken(
                power = 3,
                toughness = 3,
                colors = setOf(Color.RED),
                creatureTypes = setOf("Ogre"),
                imageUri = "https://cards.scryfall.io/normal/front/a/9/a99c10f3-9f11-42f1-9007-c0320a1929e0.jpg?1783942069",
            ),
            player = EffectTarget.ControllerOfTriggeringEntity,
            consequenceDescription = "let Kazuul's controller create a 3/3 red Ogre creature token",
        )
        description = "Whenever a creature an opponent controls attacks, if you're the defending player, " +
            "create a 3/3 red Ogre creature token unless that creature's controller pays {3}."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "Paul Bonner"
        flavorText = "Warning to those who scale the cliffs without paying tribute: It's a long way down."
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09154170-70f5-45ca-8903-027ad04bc98b.jpg?1783942049"
        ruling(
            "2010-03-01",
            "If you're the defending player, Kazuul's ability triggers once for each creature that attacks, " +
                "not just once per combat. The attacking player chooses whether to pay {3} or let you have an " +
                "Ogre token each time one of those abilities resolves."
        )
        ruling(
            "2010-03-01",
            "In a multiplayer game, the ability checks whether you're the defending player for each individual " +
                "attacking creature. For example, if one creature attacks you and two creatures attack another " +
                "player, Kazuul's ability triggers just once."
        )
        ruling(
            "2023-07-28",
            "You're the defending player if a creature is attacking you, a planeswalker you control, or a battle you protect."
        )
    }
}
