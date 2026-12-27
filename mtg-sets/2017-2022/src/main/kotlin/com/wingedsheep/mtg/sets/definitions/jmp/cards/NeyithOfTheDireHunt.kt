package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NeyithOfTheDireHunt = card("Neyith of the Dire Hunt") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "GR"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "Whenever one or more creatures you control fight or become blocked, draw a card.\n" +
        "At the beginning of combat on your turn, you may pay {2}{R/G}. If you do, double target creature's power until end of turn. That creature must be blocked this combat if able. ({R/G} can be paid with either {R} or {G}.)"

    triggeredAbility {
        val creatures = Triggers.a(GameObjectFilter.Creature.youControl())
        trigger = Triggers.or(creatures.fights(batch = true), creatures.oneOrMoreBecomeBlocked())
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val creature = target(TargetFilter.Creature)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{2}{R/G}"),
            then = Effects.ModifyStats(
                power = DynamicAmounts.powerOf(creature),
                toughness = DynamicAmounts.fixed(0),
                target = creature
            ) then Effects.MustBeBlocked(creature, allCreatures = false, duration = Duration.EndOfCombat)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Magali Villeneuve"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c1eed0f-9692-44c0-b1ad-afa691165d52.jpg?1783930499"
        ruling("2020-06-23", "If each creature the defending player controls can’t block for any reason (such as being tapped), then the target creature isn’t blocked. If there’s a cost associated with blocking the target creature, the defending player isn’t forced to pay that cost, so it doesn’t have to be blocked in that case either.")
        ruling("2020-06-23", "A creature “fights” when an effect instructs it to fight. Dealing combat damage isn’t fighting.")
        ruling("2020-06-23", "The defending player, not you, chooses which creature blocks the target creature.")
        ruling("2020-06-23", "You draw just one card as Neyith’s first ability resolves, no matter how many creatures you control fought or became blocked.")
        ruling("2020-06-23", "If an effect instructs you to “double” a creature’s power, that creature gets +X/+0, where X is its power as that effect begins to apply. If its power is negative, instead it gets -X/-0 where X is how far below 0 its power is. The value of X won’t change if another effect alters the creature’s power later in the turn.")
        ruling("2020-06-23", "While resolving Neyith’s last ability, you can’t pay multiple times to double a creature’s power more than once or to double more than one creature’s power.")
        ruling("2020-06-23", "If the target creature has menace, two creatures must block it if able.")
        ruling("2020-06-23", "Only one creature is required to block the target creature. Other creatures may also block it and are free to block other creatures or not block at all.")
    }
}
