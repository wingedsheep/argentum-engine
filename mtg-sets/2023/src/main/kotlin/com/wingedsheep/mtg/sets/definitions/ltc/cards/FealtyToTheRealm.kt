package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.DesignationControlsEnchantedPermanent
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FealtyToTheRealm = card("Fealty to the Realm") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, you become the monarch.\n" +
        "The monarch controls enchanted creature.\n" +
        "Enchanted creature attacks each combat if able and can't attack you."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    staticAbility {
        ability = DesignationControlsEnchantedPermanent(PlayerDesignation.MONARCH)
    }

    staticAbility {
        ability = MustAttack(GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantAttackYou(GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Lorenzo Mastroianni"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/017a5dbf-5773-448d-abf3-9a3d42bde9e5.jpg?1783916032"
        ruling("2023-06-16", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2023-06-16", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2023-06-16", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2023-06-16", "The timestamp of Fealty to the Realm's control-changing effect is the time at which it entered the battlefield and won't change when another player becomes the monarch. This means that, if another player gains control of the creature enchanted with Fealty to the Realm, they won't lose control of it when another player becomes the monarch. When (or if) that control-changing effect ends, the enchanted creature will then be controlled by the current monarch, which might be a different player than it was when that control-changing effect began.")
        ruling("2023-06-16", "If the monarch leaves the game, and that player is the owner of Fealty to the Realm, the active player or the next player in turn order becomes the monarch. That player gains control of the enchanted creature for a very brief moment. At the same time, Fealty to the Realm leaves the game, and control of the enchanted creature reverts to its owner (unless another control-changing effect applies.)")
        ruling("2023-06-16", "If the monarch leaves the game, and that player is not the owner of Fealty to the Realm, the active player or the next player in turn order becomes the monarch and thus gains control of the enchanted creature.")
        ruling("2023-06-16", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2023-06-16", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2023-06-16", "In the case where Fealty to the Realm is enchanting a creature but there is no monarch, the second ability will create a control-changing effect with the timestamp mentioned above, but that effect won't do anything until a player becomes the monarch.")
    }
}
