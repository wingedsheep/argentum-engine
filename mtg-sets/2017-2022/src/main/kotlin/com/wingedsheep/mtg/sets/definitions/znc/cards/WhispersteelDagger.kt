package com.wingedsheep.mtg.sets.definitions.znc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WhispersteelDagger = card("Whispersteel Dagger") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+0.\n" +
        "Whenever equipped creature deals combat damage to a player, you may cast a creature spell from " +
        "that player's graveyard this turn, and you may spend mana as though it were mana of any color to " +
        "cast that spell.\n" +
        "Equip {3}"

    staticAbility {
        ability = ModifyStats(2, 0, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.GrantStaticAbility(
            MayCastFromGraveyard(
                filter = GameObjectFilter.Creature.ownedBy(EffectTarget.PlayerRef(Player.TriggeringPlayer)),
                fromAnyGraveyard = true,
                withAnyManaColor = true
            ),
            EffectTarget.Controller,
            Duration.NextUse("you cast a creature spell from that player's graveyard")
        )
        description = "Whenever equipped creature deals combat damage to a player, you may cast a creature " +
            "spell from that player's graveyard this turn, and you may spend mana as though it were mana " +
            "of any color to cast that spell."
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bcf89c2-32cc-4c26-8fe4-8cf54f5a2675.jpg?1783929493"
        ruling("2020-09-25", "You don’t choose a card to cast as Whispersteel Dagger’s ability resolves. You simply get a permission to cast one later.")
        ruling("2020-09-25", "You’ll still pay all costs for a spell cast this way, including additional costs. You may also pay alternative costs if any are available.")
        ruling("2020-09-25", "In a multiplayer game, if a player leaves the game, all cards that player owns leave as well. If you leave the game, any spells and/or permanents you control from Whispersteel Dagger’s ability are exiled.")
        ruling("2020-09-25", "You must follow the normal timing permissions and restrictions for the spell you wish to cast.")
    }
}
