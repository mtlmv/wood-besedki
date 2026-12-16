import type {MetadataRoute} from 'next';

export default function robots():MetadataRoute.Robots{
 return {
  rules:{userAgent:'*',allow:'/',disallow:['/api/','/cart','/order','/favorites']},
  sitemap:'https://wood-besedki.ru/sitemap.xml',
 };
}
