package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val HardyOutlander = card("Hardy Outlander") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Enchantment — Background"
    oracleText = "Commander creatures you own have \"Whenever this creature attacks a player, if no opponent has " +
        "more life than that player, another target creature you control gets +X/+X until end of turn, " +
        "where X is this creature's power.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.attacks(setOf(AttackPredicate.DefenderIsPlayer)),
                interveningIf = Conditions.CompareAmounts(DynamicAmounts.lifeTotal(Player.DefendingPlayer), ComparisonOperator.GTE, DynamicAmounts.greatestAmongPlayers(DynamicAmounts.lifeTotal(Player.Candidate), Player.EachOpponent)),
                targetRequirement = TargetObject(filter = TargetFilter.OtherCreatureYouControl),
                effect = Effects.ModifyStats(DynamicAmounts.sourcePower(), DynamicAmounts.sourcePower(), EffectTarget.ContextTarget(0))
            ),
            filter = GroupFilter(GameObjectFilter.Creature.commander().ownedByYou())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "235"
        artist = "Kim Sokol"
        flavorText = "You're a born explorer, happiest forging your way through the untamed wilds."
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44498893-3ff8-4d1e-abdf-4579e0c67020.jpg?1783922711"
        ruling("2022-06-10", "You can choose two commanders that are the same color or colors.")
        ruling("2022-06-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2022-06-10", "If the commander creature leaves the battlefield before its triggered ability resolves, use its power as it last existed on the battlefield to determine the value of X.")
        ruling("2022-06-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2022-06-10", "The ability granted by Hardy Outlander is looking to see if any of the attacking player's opponents have a higher life total than that defending player. The attacking player's life total is not included in this comparison.")
        ruling("2022-06-10", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders’ combined color identities.")
        ruling("2022-06-10", "The value of X is determined only as the granted triggered ability resolves. Once that happens, the value of X won't change later in the turn even if the commander creature's power changes.")
        ruling("2022-06-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2022-06-10", "If the commander creature's power is negative as its triggered ability resolves, X is considered to be 0.")
        ruling("2022-06-10", "If you control a Background that grants an ability to commander creatures you own, and you own more than one commander creature, each of them will have that ability.")
        ruling("2022-06-10", "If your commander loses the choose a Background ability or stops being a Background during the game, as appropriate, it is still your commander.")
        ruling("2022-06-10", "Choose a Background is a variant of the partner ability. You may have two commanders if one of them is a legendary creature with the choose a background ability and the other is a legendary Background enchantment. Backgrounds and cards with choose a Background do not interact with cards which have any other partner ability.")
        ruling("2022-06-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won’t have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined (although your Background won’t usually be a creature anyway).")
        ruling("2022-06-10", "If a card refers to a commander creature you own, a Background won't usually be counted or included for that effect. If another spell or ability causes your Background to become a creature, however, it will be included. Any effect that refers to your commander or a commander you own or control without specifying creature will apply to a Background that is your commander, as appropriate.")
    }
}
