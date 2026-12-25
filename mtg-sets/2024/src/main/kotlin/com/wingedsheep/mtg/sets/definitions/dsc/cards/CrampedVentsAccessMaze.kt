package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CrampedVentsAccessMaze = card("Cramped Vents // Access Maze") {
    layout = CardLayout.SPLIT
    colorIdentity = "B"

    face("Cramped Vents") {
        manaCost = "{3}{B}"
        typeLine = "Enchantment — Room"
        oracleText = "When you unlock this door, this Room deals 6 damage to target creature an opponent controls. You gain life equal to the excess damage dealt this way.\n(You may cast either half. That door unlocks on the battlefield. As a sorcery, you may pay the mana cost of a locked door to unlock it.)"

        triggeredAbility {
            trigger = Triggers.self.doorUnlocked()
            val t = target(TargetFilter.CreatureOpponentControls)
            effect = Effects.Pipeline {
                val excess = runStoringNumber { Effects.DealDamage(6, t, excessDamageVariable = it) }
                run(Effects.GainLife(excess.amount))
            }
        }
    }

    face("Access Maze") {
        manaCost = "{5}{B}{B}"
        typeLine = "Enchantment — Room"
        oracleText = "Once during each of your turns, you may cast a spell from your hand by paying life equal to its mana value rather than paying its mana cost.\n(You may cast either half. That door unlocks on the battlefield. As a sorcery, you may pay the mana cost of a locked door to unlock it.)"

        staticAbility {
            ability = GrantAlternativeCastingCost(
                cost = "{0}",
                additionalCosts = listOf(Costs.additional.PayLifeEqualToManaValueOfSpell),
                oncePerTurn = true,
                duringYourTurnOnly = true
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Arthur Yuan"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7ba1e27e-ed0d-438c-9ec6-a48a04718512.jpg?1783909659"
        ruling("2024-09-20", "In some unusual cases, Cramped Vents may have deathtouch. Even 1 damage dealt to a creature from a source with deathtouch is considered lethal damage, so any amount greater than that will cause excess damage to be dealt, even if the total amount of damage isn't greater than the creature's toughness.")
        ruling("2024-09-20", "If a spell or ability would create a copy of a Room spell on the stack, the copy retains the choice of which door was cast but also retains the full characteristics of the spell. The characteristics of the door that wasn't cast are still ignored while the copy is on the stack, and when the copy resolves, the token it becomes will enter with the appropriate door unlocked.")
        ruling("2024-09-20", "An ability that triggers \"when you unlock this door\" triggers when that door becomes unlocked. This can happen one of two ways: (1) the door becomes unlocked on the battlefield or (2) the door becomes unlocked as the Room enters the battlefield because you cast the corresponding half. In the latter case, since the door becoming unlocked is what causes the ability to trigger, effects that cause abilities that trigger when a permanent enters to trigger an additional time (such as that of Panharmonicon) won't apply.")
        ruling("2024-09-20", "Some abilities allow you to unlock a door of a Room you control. You can't choose to unlock a door that's already unlocked with such an ability. If such an ability requires a target, you can target a Room even if both of its doors are unlocked, but the ability won't do anything when it resolves.")
        ruling("2024-09-20", "Some abilities allow you to lock a door of a Room you control. You can't choose to lock a door that's already locked with such an ability. If such an ability requires a target, you can target a Room even if both of its doors are locked, but the ability won't do anything when it resolves.")
        ruling("2024-09-20", "If neither door of a Room is unlocked, it's a Room enchantment with no name and no abilities.")
        ruling("2024-09-20", "An ability that triggers \"whenever you fully unlock a Room\" triggers when a door becomes unlocked and the other door of that Room is already unlocked, or when both doors of that Room become unlocked simultaneously.")
        ruling("2024-09-20", "Each Room card is a single card. For example, if you discard a Room card, you've discarded one card, not two. If an effect counts the number of enchantment cards in your graveyard, Bottomless Pool // Locker Room counts once, not twice.")
        ruling("2024-09-20", "The spells you cast using Access Maze's ability have an alternative cost that's paying life equal to their mana value. You can't choose to pay their mana cost and may not pay any other alternative costs. You may still pay for additional costs, such as kicker costs, and you may pay mana for those as normal. If the spell has mandatory additional costs, you must pay those.")
        ruling("2024-09-20", "If a Room enters from any zone other than the stack, it will enter with both halves locked.")
        ruling("2024-09-20", "Room cards have two card faces with a shared type line on a single card. The characteristics of the door you didn't cast are ignored while the spell is on the stack.")
        ruling("2024-09-20", "To cast a Room spell, choose a half (or \"door\") to cast. There's no way to cast both halves of a Room card. When the Room spell resolves, the corresponding door becomes unlocked as the Room enters.")
        ruling("2024-09-20", "Excess damage has been dealt to a creature if the damage dealt to it is greater than lethal damage. Usually, this means damage greater than its toughness, although damage already marked on the creature is taken into account.")
        ruling("2024-09-20", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the door you're casting. For example, if an effect allows you to cast a permanent spell with mana value 3 or less from among cards in your graveyard, you could cast Bottomless Pool this way, but not Locker Room.")
        ruling("2024-09-20", "While on the battlefield, a Room's characteristics are a combination of the characteristics of its unlocked doors. For example, if Bottomless Pool // Locker Room is on the battlefield with both doors unlocked, its names are Bottomless Pool and Locker Room, its mana value is 6, it's a Room Enchantment, and it has the abilities in each door's text box.")
        ruling("2024-09-20", "You follow all timing rules for spells cast with Access Maze's ability.")
        ruling("2024-09-20", "While in any zone other than the stack or the battlefield, a Room card's characteristics are a combination of its two doors. For example, Bottomless Pool // Locker Room has a mana value of 6 while it's in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Bottomless Pool // Locker Room.")
        ruling("2024-09-20", "Each Room card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2024-09-20", "Some doors have abilities that trigger whenever you unlock that door and require one or more targets. You can unlock that door even if there would be insufficient legal targets for that triggered ability. The triggered ability won't go on the stack.")
        ruling("2024-09-20", "Any time you have priority during a main phase of your turn and the stack is empty, you may pay the mana cost of a locked door (also called its \"unlock cost\"). That door becomes unlocked. This is a special action. It doesn't use the stack and can't be responded to.")
    }
}
