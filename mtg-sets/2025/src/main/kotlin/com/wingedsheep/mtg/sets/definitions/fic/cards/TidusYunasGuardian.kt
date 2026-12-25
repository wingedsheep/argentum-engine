package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val TidusYunasGuardian = card("Tidus, Yuna's Guardian") {
    manaCost = "{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "At the beginning of combat on your turn, you may move a counter from target creature you control " +
        "onto a second target creature you control.\n" +
        "Cheer — Whenever one or more creatures you control with counters on them deal combat damage to a " +
        "player, you may draw a card and proliferate. Do this only once each turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val first = target(TargetFilter.CreatureYouControl)
        val second = target(TargetOther(TargetObject(filter = TargetFilter.CreatureYouControl), excludeSource = false))
        effect = Effects.May(Effects.MoveCounterOfAnyKind(first, second))
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl().withAnyCounter()).dealCombatDamageToAPlayer()
        effectOncePerTurn = true
        effect = Effects.May(Effects.DrawCards(1) then Effects.Proliferate())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Nijihayashi"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2cfd4494-346c-4cbc-8072-e267254cefcc.jpg?1783906372"
        ruling("2025-06-06", "If a player or permanent has more than one kind of counter on it, and you choose for it to get additional counters, it must get one of each kind of counter it already has. You can't have it get just one kind of counter it already has and not the others.")
        ruling("2025-06-06", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it's too late for anyone to respond.")
        ruling("2025-06-06", "You don't have to choose every permanent or player that has a counter—only the ones you want to add counters to. Since \"any number\" includes zero, you don't have to choose any permanents at all, and you don't have to choose any players at all.")
        ruling("2025-06-06", "When you proliferate, you can choose any permanent that has a counter, including ones controlled by opponents. You can choose any player who has a counter, including opponents. You can't choose cards in any zone other than the battlefield, even if they have counters on them.")
        ruling("2025-06-06", "To move a counter from one permanent to another, the counter is removed from the first permanent and put on the second. Any abilities that care about a counter being removed from or put onto a permanent will apply.")
    }
}
