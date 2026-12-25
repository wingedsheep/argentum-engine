package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChampionsOfMinasTirith = card("Champions of Minas Tirith") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 4
    toughness = 6
    oracleText = "When this creature enters, you become the monarch.\n" +
        "At the beginning of combat on each opponent's turn, if you're the monarch, that opponent may pay " +
        "{X}, where X is the number of cards in their hand. If they don't, they can't attack you this combat."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouAreTheMonarch
        effect = Effects.MayPay(
            cost = Effects.PayDynamicMana(DynamicAmounts.count(Player.ActivePlayer, Zone.HAND), payer = Player.ActivePlayer),
            then = Effects.Nothing,
            otherwise = Effects.GrantStaticAbility(
                CantAttackYou(GroupFilter(GameObjectFilter.Creature.controlledByActivePlayer())),
                EffectTarget.Controller, Duration.EndOfCombat
            ),
            decisionMaker = EffectTarget.PlayerRef(Player.ActivePlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Tatiana Kirgetova"
        flavorText = "\"The Realm of Sauron is ended forever!\""
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34301efe-7085-476b-90e6-7ecd778b2970.jpg?1783916037"
        ruling("2023-06-16", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2023-06-16", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2023-06-16", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2023-06-16", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2023-06-16", "An opponent who chooses not to pay {X} for Champions of Minas Tirith's last ability can still attack planeswalkers you control or battles you're protecting.")
        ruling("2023-06-16", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
    }
}
