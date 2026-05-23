import { PrismaClient } from '@prisma/client';

const prisma = new PrismaClient();

async function main() {
  console.log('🌱 Seeding Tualiado database...');

  // =============================================
  // Phase 1: Oficios del hogar
  // =============================================
  const phase1Categories = [
    {
      name: 'Plomería',
      slug: 'plomeria',
      icon: 'wrench',
      description: 'Reparación de tuberías, grifería, destape de cañerías, instalaciones sanitarias, pozos sépticos.',
      phase: 1,
      sortOrder: 1,
    },
    {
      name: 'Electricidad',
      slug: 'electricidad',
      icon: 'bolt',
      description: 'Instalaciones eléctricas, reparación de cortocircuitos, iluminación, cableado, tableros.',
      phase: 1,
      sortOrder: 2,
    },
    {
      name: 'Albañilería',
      slug: 'albanileria',
      icon: 'bricks',
      description: 'Construcción de muros, reformas, pisos, reparaciones estructurales, enlucidos.',
      phase: 1,
      sortOrder: 3,
    },
    {
      name: 'Pintura',
      slug: 'pintura',
      icon: 'paint-roller',
      description: 'Pintura interior y exterior, lacado, impermeabilización, decoración de paredes.',
      phase: 1,
      sortOrder: 4,
    },
    {
      name: 'Cerrajería',
      slug: 'cerrajeria',
      icon: 'key',
      description: 'Apertura de cerraduras, cambio de chapas, instalación de cerraduras de seguridad.',
      phase: 1,
      sortOrder: 5,
    },
    {
      name: 'Limpieza',
      slug: 'limpieza',
      icon: 'sparkles',
      description: 'Limpieza del hogar, limpieza profunda, limpieza post-construcción, desinfección.',
      phase: 1,
      sortOrder: 6,
    },
  ];

  // =============================================
  // Phase 2: Servicios personales
  // =============================================
  const phase2Categories = [
    {
      name: 'Jardinería',
      slug: 'jardineria',
      icon: 'plant',
      description: 'Mantenimiento de jardines, podas, diseño de espacios verdes, fumigación.',
      phase: 2,
      sortOrder: 7,
      isActive: false,
    },
    {
      name: 'Climatización',
      slug: 'climatizacion',
      icon: 'air-conditioning',
      description: 'Instalación y reparación de aires acondicionados, ventilación, mantenimiento.',
      phase: 2,
      sortOrder: 8,
      isActive: false,
    },
    {
      name: 'Carpintería',
      slug: 'carpinteria',
      icon: 'hammer',
      description: 'Muebles a medida, reparación de puertas y ventanas, closets, cocinas.',
      phase: 2,
      sortOrder: 9,
      isActive: false,
    },
    {
      name: 'Mudanzas',
      slug: 'mudanzas',
      icon: 'truck',
      description: 'Servicio de mudanzas local, transporte de objetos pesados, embalaje.',
      phase: 2,
      sortOrder: 10,
      isActive: false,
    },
    {
      name: 'Control de plagas',
      slug: 'control-plagas',
      icon: 'bug',
      description: 'Fumigación, desratización, control de insectos, tratamiento preventivo.',
      phase: 2,
      sortOrder: 11,
      isActive: false,
    },
  ];

  // =============================================
  // Phase 3: Servicios profesionales
  // =============================================
  const phase3Categories = [
    {
      name: 'Odontología',
      slug: 'odontologia',
      icon: 'dental',
      description: 'Consultas odontológicas, limpiezas, ortodoncia, endodoncia.',
      phase: 3,
      sortOrder: 12,
      isActive: false,
    },
    {
      name: 'Abogados',
      slug: 'abogados',
      icon: 'scale',
      description: 'Consultas legales, trámites, contratos, asesoría jurídica.',
      phase: 3,
      sortOrder: 13,
      isActive: false,
    },
    {
      name: 'Contabilidad',
      slug: 'contabilidad',
      icon: 'calculator',
      description: 'Declaraciones de impuestos, asesoría fiscal, contabilidad empresarial.',
      phase: 3,
      sortOrder: 14,
      isActive: false,
    },
    {
      name: 'Tutores',
      slug: 'tutores',
      icon: 'book',
      description: 'Clases particulares, tutorías académicas, preparación de exámenes.',
      phase: 3,
      sortOrder: 15,
      isActive: false,
    },
    {
      name: 'Tecnología',
      slug: 'tecnologia',
      icon: 'device-laptop',
      description: 'Reparación de computadores, redes, soporte técnico, instalación de software.',
      phase: 3,
      sortOrder: 16,
      isActive: false,
    },
  ];

  const allCategories = [
    ...phase1Categories,
    ...phase2Categories,
    ...phase3Categories,
  ];

  for (const category of allCategories) {
    await prisma.serviceCategory.upsert({
      where: { slug: category.slug },
      update: category,
      create: {
        ...category,
        isActive: true,
      },
    });
  }

  console.log(`✅ ${allCategories.length} categories seeded`);
  console.log(`   Phase 1 (active): ${phase1Categories.length} categories`);
  console.log(`   Phase 2 (inactive): ${phase2Categories.length} categories`);
  console.log(`   Phase 3 (inactive): ${phase3Categories.length} categories`);
  console.log('🎉 Seed completed successfully!');
}

main()
  .catch((e) => {
    console.error('❌ Seed failed:', e);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
