package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Lineprancers = card("Lineprancers") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur Performer"
    power = 2
    toughness = 2
    oracleText = "When Lineprancers enters, you get {TK}{TK}, then you may put a power and toughness sticker on a creature you own.\n" +
        "{3}{G}: Target creature you don't control blocks target creature you control with a power and toughness sticker on it other than Lineprancers this turn if able."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 2, EffectTarget.Controller) then
            Effects.PutSticker(StickerKind.POWER_TOUGHNESS, filter = GameObjectFilter.Creature)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{G}")
        val blocker = target(TargetFilter.Creature.youDontControl())
        val attacker = target(TargetFilter.OtherCreatureYouControl.withSticker(StickerKind.POWER_TOUGHNESS))
        // With only one target still legal the ability has no effect at all (2022-10-07 ruling).
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Creature, attacker),
            Effects.ForceBlock(blocker, attacker)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "146"
        artist = "Ben Maier"
        flavorText = "Can you do the can-can-can-can?"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17fbb63c-ffc7-4183-a5e2-b55b035dc033.jpg?1783920552"
        ruling("2022-10-07", "If a creature is required to block a creature with menace, another creature must also block that creature if able. If none can, the creature that’s required to block can block another creature or not block at all.")
        ruling("2022-10-07", "If either target of the activated ability is illegal as the ability tries to resolve, it will have no effect. If both targets become illegal, the ability won’t resolve at all.")
        ruling("2022-10-07", "Once the activated ability resolves, the blocking requirement is set, even if the second target creature loses its power and toughness sticker before blockers are declared.")
        ruling("2022-10-07", "Activating the last ability doesn’t mean you have to attack with the target creature you control.")
        ruling("2022-10-07", "If the creature you control does attack, and the creature you don’t control can’t block it for any reason (such as being tapped), then it doesn’t block. If there’s a cost associated with having it block the creature, its controller isn’t forced to pay that cost, so it doesn’t have to block in that case either. That creature is then free to block another creature or to not block at all.")
        ruling("2022-10-07", "Creatures other than the first target creature may also block the second target creature.")
    }
}
